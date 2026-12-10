package ma.livreat.fidelite.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Points de fidélité des clients, conservés en mémoire (perdus au redémarrage du service).
 */
@Service
public class LoyaltyService {

    private static final Logger log = LoggerFactory.getLogger(LoyaltyService.class);

    private final Map<String, Integer> pointsByCustomer = new ConcurrentHashMap<>();

    /** Ajoute des points au compte du client et affiche son nouveau solde. */
    public void credit(String customerName, int points) {
        int balance = pointsByCustomer.merge(customerName, points, Integer::sum);
        log.info("Fidélité : +{} points pour {}, solde = {}", points, customerName, balance);
    }
}
