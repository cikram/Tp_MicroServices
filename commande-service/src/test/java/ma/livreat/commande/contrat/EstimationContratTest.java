package ma.livreat.commande.contrat;

import ma.livreat.commande.client.DeliveryEstimate;
import ma.livreat.commande.client.EstimationRequest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test de contrat côté consommateur : Commande vérifie qu'il envoie et comprend ce que le contrat décrit.
 * Le fichier contrats/estimation-v1.json est partagé avec Livraison, qui rejoue le même contrat (pytest).
 * Maven exécute les tests depuis le dossier du service : le dossier des contrats est son voisin.
 */
class EstimationContratTest {

    private static final Path CONTRAT = Path.of("..", "contrats", "estimation-v1.json");

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void la_requete_envoyee_respecte_le_contrat() throws Exception {
        JsonNode contrat = mapper.readTree(Files.readString(CONTRAT));
        JsonNode corpsAttendu = contrat.get("requete").get("corps");

        // On lit l'exemple du contrat avec le record de Commande, puis on le réécrit en JSON :
        // si un nom de champ diffère du contrat, le JSON obtenu n'est plus identique à l'exemple
        EstimationRequest requete = mapper.treeToValue(corpsAttendu, EstimationRequest.class);

        assertEquals(corpsAttendu, mapper.valueToTree(requete));
    }

    @Test
    void la_reponse_du_contrat_est_comprise_par_commande() throws Exception {
        JsonNode contrat = mapper.readTree(Files.readString(CONTRAT));
        JsonNode corpsReponse = contrat.get("reponse").get("corps");

        DeliveryEstimate estimation = mapper.treeToValue(corpsReponse, DeliveryEstimate.class);

        assertEquals(31, estimation.estimatedMinutes());
        assertEquals(10, estimation.deliveryFee());
    }
}
