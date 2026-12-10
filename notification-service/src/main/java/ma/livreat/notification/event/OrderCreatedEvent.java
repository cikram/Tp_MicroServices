package ma.livreat.notification.event;

public record OrderCreatedEvent(
        String messageId,
        Long orderId,
        String customerName) {
}