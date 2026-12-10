package ma.livreat.commande.dto;

import ma.livreat.commande.model.Order;
import ma.livreat.commande.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * DTO de sortie : la représentation JSON d'une commande.
 */
public record OrderResponse(
        Long id,
        Long restaurantId,
        String customerName,
        String deliveryAddress,
        List<OrderLineResponse> lines,
        BigDecimal total,
        OrderStatus status,
        Instant createdAt,
        Integer estimatedMinutes,
        Integer deliveryFee) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getRestaurantId(),
                order.getCustomerName(),
                order.getDeliveryAddress(),
                order.getLines().stream().map(OrderLineResponse::from).toList(),
                order.getTotal(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getEstimatedMinutes(),
                order.getDeliveryFee());
    }
}
