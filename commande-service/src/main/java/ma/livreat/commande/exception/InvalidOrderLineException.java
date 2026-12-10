package ma.livreat.commande.exception;

public class InvalidOrderLineException extends RuntimeException {

    public InvalidOrderLineException(String message) {
        super(message);
    }
}