package ma.livreat.commande.client;

/**
 * Réponse du service Livraison : durée totale (minutes) et frais de livraison (DH).
 */
public record DeliveryEstimate(int estimatedMinutes, int deliveryFee) {
}
