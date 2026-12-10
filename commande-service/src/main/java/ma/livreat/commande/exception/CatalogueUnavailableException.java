package ma.livreat.commande.exception;

public class CatalogueUnavailableException extends RuntimeException {

    public CatalogueUnavailableException(Throwable cause) {
        super("Le service Catalogue est momentanément indisponible", cause);
    }
}