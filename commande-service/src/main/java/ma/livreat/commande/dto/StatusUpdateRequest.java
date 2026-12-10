package ma.livreat.commande.dto;

import jakarta.validation.constraints.NotNull;
import ma.livreat.commande.model.OrderStatus;

/**
 * DTO d'entrée : le nouveau statut demandé pour une commande.
 */
public record StatusUpdateRequest(
        @NotNull(message = "le statut est obligatoire") OrderStatus status) {
}
