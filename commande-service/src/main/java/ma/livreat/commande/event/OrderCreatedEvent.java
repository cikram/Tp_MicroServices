package ma.livreat.commande.event;

import ma.livreat.commande.model.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Événement « une commande a été créée », publié dans le topic « commandes.creees ».
 * Son contrat est le JSON produit, pas cette classe : chaque consommateur définit la sienne.
 *
 * @param messageId identifiant unique de l'événement, utilisé par les consommateurs pour écarter les doublons
 * @param orderId   identifiant de la commande créée
 */
public record OrderCreatedEvent(
        String messageId,
        Long orderId,
        Long restaurantId,
        String customerName,
        String deliveryAddress,
        BigDecimal total,
        Instant occurredAt) {

    public static OrderCreatedEvent of(Order order) {
        return new OrderCreatedEvent(UUID.randomUUID().toString(), order.getId(),
                order.getRestaurantId(), order.getCustomerName(), order.getDeliveryAddress(), order.getTotal(), Instant.now());
    }
}
