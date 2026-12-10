package ma.livreat.commande.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * DTO d'entrée : une ligne de la commande envoyée par le client.
 * Le prix unitaire est fourni par le client dans ce TP1 uniquement :
 * au TP2, le service Commande le demandera au service Catalogue, son propriétaire.
 */
public record OrderLineRequest(
        @NotNull(message = "l'identifiant du plat est obligatoire") Long dishId,
        @NotNull(message = "la quantité est obligatoire")
        @Positive(message = "la quantité doit être strictement positive") Integer quantity)
        {
}
