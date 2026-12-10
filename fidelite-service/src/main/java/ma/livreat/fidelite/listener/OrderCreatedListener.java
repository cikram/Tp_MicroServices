package ma.livreat.fidelite.listener;

import ma.livreat.fidelite.event.OrderCreatedEvent;
import ma.livreat.fidelite.service.LoyaltyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedListener.class);

    private final LoyaltyService loyalty;

    private final Set<String> processedIds = ConcurrentHashMap.newKeySet();

    public OrderCreatedListener(LoyaltyService loyalty) {
        this.loyalty = loyalty;
    }

    @KafkaListener(topics = "commandes.creees")
    public void onOrderCreated(OrderCreatedEvent event) {
        if (processedIds.contains(event.messageId())) {
            log.info("Doublon ignoré : {}", event.messageId());
            return;
        }

        int points = event.total().intValue();
        loyalty.credit(event.customerName(), points);

        processedIds.add(event.messageId());
    }
}