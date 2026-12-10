package ma.livreat.commande.dto;

import ma.livreat.commande.model.OrderLine;

import java.math.BigDecimal;

/**
 * DTO de sortie : une ligne de commande avec son sous-total.
 */
public record OrderLineResponse(Long dishId, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {

    public static OrderLineResponse from(OrderLine line) {
        return new OrderLineResponse(line.dishId(), line.quantity(), line.unitPrice(), line.subtotal());
    }
}
