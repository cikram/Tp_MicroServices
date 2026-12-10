package ma.livreat.commande.exception;

/**
 * Levée quand une commande demandée n'existe pas (traduite en 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
