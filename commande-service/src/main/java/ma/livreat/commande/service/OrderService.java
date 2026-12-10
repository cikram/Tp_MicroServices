package ma.livreat.commande.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import ma.livreat.commande.client.CatalogueClient;
import ma.livreat.commande.client.CatalogueDish;
import ma.livreat.commande.client.LivraisonClient;
import ma.livreat.commande.dto.OrderLineRequest;
import ma.livreat.commande.dto.OrderRequest;
import ma.livreat.commande.dto.OrderResponse;
import ma.livreat.commande.event.OrderCreatedEvent;
import ma.livreat.commande.event.OrderEventPublisher;
import ma.livreat.commande.exception.InvalidOrderLineException;
import ma.livreat.commande.exception.InvalidStatusTransitionException;
import ma.livreat.commande.exception.ResourceNotFoundException;
import ma.livreat.commande.model.Order;
import ma.livreat.commande.model.OrderLine;
import ma.livreat.commande.model.OrderStatus;
import ma.livreat.commande.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Règles métier du cycle de vie d'une commande.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CatalogueClient catalogueClient;
    private final OrderEventPublisher eventPublisher;
    private final LivraisonClient livraisonClient;
    // TP5 : métrique métier, nombre de commandes créées
    private final Counter ordersCreated;

    // Mémoire de l'idempotence : clé Idempotency-Key -> identifiant de la commande créée
    private final ConcurrentHashMap<String, Long> processedKeys = new ConcurrentHashMap<>();

    public OrderService(OrderRepository orderRepository, CatalogueClient catalogueClient,
                        OrderEventPublisher eventPublisher, LivraisonClient livraisonClient,
                        MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.catalogueClient = catalogueClient;
        this.eventPublisher = eventPublisher;
        this.livraisonClient = livraisonClient;
        this.ordersCreated = Counter.builder("livreat.orders.created")
                .description("Commandes créées")
                .register(meterRegistry);
    }

    public List<OrderResponse> findAll(OrderStatus status) {
        return orderRepository.findAll().stream()
                .filter(o -> status == null || o.getStatus() == status)
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse findById(Long id) {
        return OrderResponse.from(getOrderOrThrow(id));
    }

    public OrderResponse create(OrderRequest request, String idempotencyKey) {
        // Clé déjà connue : on renvoie la commande existante, sans appeler le Catalogue
        if (idempotencyKey != null) {
            Long existingId = processedKeys.get(idempotencyKey);
            if (existingId != null) {
                return findById(existingId);
            }
        }

        List<OrderLine> lines = request.lines().stream()
                .map(line -> toOrderLine(request.restaurantId(), line))
                .toList();
        Order order = new Order(request.restaurantId(), request.customerName(),
                request.deliveryAddress(), lines);

        // Estimation facultative : si Livraison est indisponible, la commande passe sans estimation
        int itemCount = request.lines().stream().mapToInt(OrderLineRequest::quantity).sum();
        livraisonClient.estimate(request.deliveryAddress(), itemCount)
                .ifPresent(e -> order.setDeliveryEstimate(e.estimatedMinutes(), e.deliveryFee()));

        Order saved = orderRepository.save(order);
        ordersCreated.increment();
        eventPublisher.publish(OrderCreatedEvent.of(saved));
        OrderResponse created = OrderResponse.from(saved);

        // On mémorise la clé seulement après une création réussie
        if (idempotencyKey != null) {
            processedKeys.put(idempotencyKey, created.id());
        }
        return created;
    }

    // Le prix et la disponibilité viennent du Catalogue, leur seul propriétaire
    private OrderLine toOrderLine(Long restaurantId, OrderLineRequest line) {
        CatalogueDish dish = catalogueClient.findDish(restaurantId, line.dishId())
                .orElseThrow(() -> new InvalidOrderLineException(
                        "Le plat " + line.dishId() + " n'existe pas dans le restaurant "
                                + restaurantId));

        if (!dish.available()) {
            throw new InvalidOrderLineException(
                    "Le plat " + dish.id() + " (" + dish.name() + ") n'est pas disponible");
        }

        return new OrderLine(line.dishId(), line.quantity(), dish.price());
    }

    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = getOrderOrThrow(id);
        // PUT est idempotent : redemander le statut actuel (cas d'un retry) ne change rien
        if (order.getStatus() == newStatus) {
            return OrderResponse.from(order);
        }
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(id, order.getStatus(), newStatus);
        }
        order.setStatus(newStatus);
        return OrderResponse.from(orderRepository.save(order));
    }

    private Order getOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La commande " + id + " n'existe pas"));
    }
}