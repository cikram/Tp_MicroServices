package ma.livreat.commande.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Modèle interne : une commande passée par un client auprès d'un restaurant.
 */
public class Order {

    private Long id;
    private final Long restaurantId;
    private final String customerName;
    private final String deliveryAddress;
    private final List<OrderLine> lines;
    private OrderStatus status;
    private final Instant createdAt;
    private Integer estimatedMinutes;   // null si le service Livraison était indisponible
    private Integer deliveryFee;

    public Order(Long restaurantId, String customerName, String deliveryAddress, List<OrderLine> lines) {
        this.restaurantId = restaurantId;
        this.customerName = customerName;
        this.deliveryAddress = deliveryAddress;
        this.lines = List.copyOf(lines);
        this.status = OrderStatus.VALIDATED;   // une commande naît validée
        this.createdAt = Instant.now();
    }

    public BigDecimal getTotal() {
        return lines.stream()
                .map(OrderLine::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRestaurantId() { return restaurantId; }
    public String getCustomerName() { return customerName; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public List<OrderLine> getLines() { return lines; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }

    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public Integer getDeliveryFee() { return deliveryFee; }
    public void setDeliveryEstimate(int estimatedMinutes, int deliveryFee) {
        this.estimatedMinutes = estimatedMinutes;
        this.deliveryFee = deliveryFee;
    }
}
