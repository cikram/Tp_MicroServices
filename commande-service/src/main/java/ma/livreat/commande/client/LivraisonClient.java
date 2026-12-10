package ma.livreat.commande.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Client HTTP du service Livraison (Python / FastAPI).
 * L'estimation est facultative : si Livraison est indisponible, la commande passe quand même.
 */
@Component
public class LivraisonClient {

    private static final Logger log = LoggerFactory.getLogger(LivraisonClient.class);

    private final RestClient restClient;

    public LivraisonClient(RestClient livraisonRestClient) {
        this.restClient = livraisonRestClient;
    }

    public Optional<DeliveryEstimate> estimate(String deliveryAddress, int itemCount) {
        try {
            DeliveryEstimate estimate = restClient.post()
                    .uri("/api/v1/estimations")
                    .body(new EstimationRequest(deliveryAddress, itemCount))
                    .retrieve()
                    .body(DeliveryEstimate.class);
            return Optional.ofNullable(estimate);
        } catch (RestClientException ex) {
            // Service arrêté, trop lent ou en erreur : l'estimation est facultative
            log.warn("Estimation de livraison indisponible : {}", ex.getMessage());
            return Optional.empty();
        }
    }
}
