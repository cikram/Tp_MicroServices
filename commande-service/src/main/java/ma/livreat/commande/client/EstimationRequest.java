package ma.livreat.commande.client;

/**
 * Corps de la requête POST /api/v1/estimations du service Livraison (copie du contrat JSON).
 */
public record EstimationRequest(String deliveryAddress, int itemCount) {
}
