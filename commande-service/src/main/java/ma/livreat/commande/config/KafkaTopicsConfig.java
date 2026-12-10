package ma.livreat.commande.config;

import ma.livreat.commande.event.OrderEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Déclare le topic dont le service Commande est propriétaire.
 * Au démarrage, Spring le crée s'il n'existe pas encore.
 */
@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic commandesCreees() {
        return TopicBuilder.name(OrderEventPublisher.TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
