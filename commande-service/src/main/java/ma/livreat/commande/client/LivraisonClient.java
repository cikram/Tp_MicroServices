package ma.livreat.commande.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Optional;

/**
 * Client HTTP du service Livraison (Python / FastAPI).
 * L'estimation est facultative : si Livraison est indisponible, la commande passe quand même.
 * TP5 : l'appel passe par un disjoncteur (circuit breaker) qui coupe les appels quand Livraison est en panne.
 */
@Component
public class LivraisonClient {

    private static final Logger log = LoggerFactory.getLogger(LivraisonClient.class);

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;
    private final Counter fallbackCounter;

    public LivraisonClient(RestClient livraisonRestClient, MeterRegistry meterRegistry) {
        this.restClient = livraisonRestClient;
        this.circuitBreaker = CircuitBreaker.of("livraison", CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .permittedNumberOfCallsInHalfOpenState(1)
                .build());
        this.circuitBreaker.getEventPublisher().onStateTransition(
                event -> log.warn("Disjoncteur Livraison : {}", event.getStateTransition()));

        this.fallbackCounter = Counter.builder("livreat.estimation.fallback")
                .description("Commandes créées sans estimation de livraison")
                .register(meterRegistry);
        Gauge.builder("livreat.livraison.circuit.open", circuitBreaker,
                        cb -> cb.getState() == CircuitBreaker.State.OPEN ? 1 : 0)
                .description("1 si le disjoncteur du service Livraison est ouvert")
                .register(meterRegistry);
    }

    public Optional<DeliveryEstimate> estimate(String deliveryAddress, int itemCount) {
        try {
            // Le disjoncteur exécute l'appel et compte son succès ou son échec
            DeliveryEstimate estimate = circuitBreaker.executeSupplier(() -> restClient.post()
                    .uri("/api/v1/estimations")
                    .body(new EstimationRequest(deliveryAddress, itemCount))
                    .retrieve()
                    .body(DeliveryEstimate.class));
            return Optional.ofNullable(estimate);
        } catch (RestClientException ex) {
            // Service arrêté, trop lent ou en erreur : l'estimation est facultative
            log.warn("Estimation de livraison indisponible : {}", ex.getMessage());
            fallbackCounter.increment();
            return Optional.empty();
        } catch (CallNotPermittedException ex) {
            // Disjoncteur ouvert : on n'appelle même pas Livraison, réponse immédiate
            log.warn("Disjoncteur ouvert : estimation de livraison ignorée");
            fallbackCounter.increment();
            return Optional.empty();
        }
    }
}
