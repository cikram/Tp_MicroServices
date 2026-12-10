package ma.livreat.commande.exception;

import ma.livreat.commande.model.OrderStatus;

/**
 * Levée quand le changement de statut demandé viole le cycle de vie
 * (par exemple livrer une commande refusée). Traduite en 409 Conflict.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(Long orderId, OrderStatus current, OrderStatus requested) {
        super("La commande " + orderId + " est au statut " + current
                + " et ne peut pas passer au statut " + requested);
    }
}
