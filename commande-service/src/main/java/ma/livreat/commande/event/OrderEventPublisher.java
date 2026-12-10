package ma.livreat.commande.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Seul endroit du service Commande qui connaît Kafka.
 */
@Component
public class OrderEventPublisher {

    public static final String TOPIC = "commandes.creees";

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final KafkaTemplate<String, OrderCreatedEvent> kafka;

    public OrderEventPublisher(KafkaTemplate<String, OrderCreatedEvent> kafka) {
        this.kafka = kafka;
    }

    public void publish(OrderCreatedEvent event) {
        String key = String.valueOf(event.orderId());

        kafka.send(TOPIC, key, event).whenComplete((result, error) -> {
            if (error != null) {
                log.error("Échec de publication de l'événement {}", event.messageId(), error);
            } else {
                log.info("Commande {} publiée : partition {}, offset {}",
                        event.orderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
