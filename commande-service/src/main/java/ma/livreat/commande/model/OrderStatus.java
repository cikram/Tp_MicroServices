package ma.livreat.commande.model;

import java.util.Set;

/**
 * Cycle de vie d'une commande, issu des événements métier du TD LivrEat.
 * Chaque statut connaît les statuts qui peuvent lui succéder.
 */
public enum OrderStatus {

    VALIDATED,       // commande validée par le client
    ACCEPTED,        // commande acceptée par le restaurant
    REJECTED,        // commande refusée par le restaurant (statut final)
    IN_PREPARATION,  // préparation commencée
    READY,           // commande prête
    PICKED_UP,       // commande récupérée par le livreur
    DELIVERED;       // commande livrée (statut final)

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case VALIDATED -> Set.of(ACCEPTED, REJECTED).contains(next);
            case ACCEPTED -> next == IN_PREPARATION;
            case IN_PREPARATION -> next == READY;
            case READY -> next == PICKED_UP;
            case PICKED_UP -> next == DELIVERED;
            case REJECTED, DELIVERED -> false;
        };
    }
}
