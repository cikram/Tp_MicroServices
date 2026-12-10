package ma.livreat.commande.model;

import java.math.BigDecimal;

/**
 * Modèle interne : une ligne de commande (un plat et sa quantité).
 * Une ligne ne change plus une fois la commande validée : un record suffit.
 */
public record OrderLine(Long dishId, int quantity, BigDecimal unitPrice) {

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
