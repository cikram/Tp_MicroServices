package ma.livreat.fidelite.event;

import java.math.BigDecimal;

public record OrderCreatedEvent(
        String messageId,
        Long orderId,
        String customerName,
        BigDecimal total) {
}