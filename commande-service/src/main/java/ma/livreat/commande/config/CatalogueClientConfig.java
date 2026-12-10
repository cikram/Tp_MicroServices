package ma.livreat.commande.config;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@EnableResilientMethods
public class CatalogueClientConfig {

    @Bean
    public RestClient catalogueRestClient(
            @Value("${livreat.catalogue.base-url}") String baseUrl,
            @Value("${livreat.catalogue.connect-timeout-ms}") long connectTimeoutMs,
            @Value("${livreat.catalogue.read-timeout-ms}") long readTimeoutMs,
            ObservationRegistry observationRegistry) {

        // Sans délai maximal, un Catalogue lent bloquerait les threads de Commande
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                // TP5 : mesure les appels et transmet l'en-tête traceparent
                .observationRegistry(observationRegistry)
                .build();
    }
}