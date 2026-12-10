package ma.livreat.notification.listener;

import ma.livreat.notification.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedListener.class);

    @KafkaListener(topics = "commandes.creees")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Notification : votre commande n°{} a été enregistrée", event.orderId());
    }
}