package ma.livreat.commande.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO d'entrée : la commande validée par le client.
 * Ni identifiant, ni statut, ni date : c'est le service qui les fixe.
 */
public record OrderRequest(
        @NotNull(message = "le restaurant est obligatoire") Long restaurantId,
        @NotBlank(message = "le nom du client est obligatoire") String customerName,
        @NotBlank(message = "l'adresse de livraison est obligatoire") String deliveryAddress,
        @NotEmpty(message = "la commande doit contenir au moins une ligne")
        List<@Valid OrderLineRequest> lines) {
}
