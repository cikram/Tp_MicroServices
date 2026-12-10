package ma.livreat.commande.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestion centralisée des erreurs : chaque exception est traduite en un corps
 * au format Problem Details (RFC 9457), avec le type de média application/problem+json.
 * Le champ "instance" est renseigné automatiquement par Spring avec le chemin de la requête.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String ERRORS_BASE_URI = "https://api.livreat.ma/errors/";

    // Ressource absente -> 404 Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setType(URI.create(ERRORS_BASE_URI + "resource-not-found"));
        problem.setTitle("Ressource introuvable");
        return problem;
    }

    // Changement de statut contraire au cycle de vie -> 409 Conflict
    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidTransition(InvalidStatusTransitionException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problem.setType(URI.create(ERRORS_BASE_URI + "invalid-status-transition"));
        problem.setTitle("Changement de statut impossible");
        return problem;
    }

    // Échec de @Valid sur un @RequestBody -> 400 Bad Request, avec le détail par champ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "La requête contient des données invalides");
        problem.setType(URI.create(ERRORS_BASE_URI + "validation-error"));
        problem.setTitle("Données invalides");
        problem.setProperty("errors", errors);
        return problem;
    }

    // Corps JSON absent ou mal formé -> 400 Bad Request
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le corps de la requête est absent ou n'est pas un JSON valide");
        problem.setType(URI.create(ERRORS_BASE_URI + "malformed-request"));
        problem.setTitle("Requête illisible");
        return problem;
    }

    // Paramètre de chemin ou de requête du mauvais type (ex. ?status=INCONNU) -> 400 Bad Request
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le paramètre '" + ex.getName() + "' a une valeur invalide : "
                        + ex.getValue());
        problem.setType(URI.create(ERRORS_BASE_URI + "invalid-parameter"));
        problem.setTitle("Paramètre invalide");
        return problem;
    }

    // Plat inexistant ou indisponible d'après le Catalogue -> 422 Unprocessable Content
    @ExceptionHandler(InvalidOrderLineException.class)
    public ProblemDetail handleInvalidOrderLine(InvalidOrderLineException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
        problem.setType(URI.create(ERRORS_BASE_URI + "invalid-order-line"));
        problem.setTitle("Ligne de commande refusée");
        return problem;
    }

    // Catalogue injoignable, trop lent ou en erreur serveur -> 503 Service Unavailable
    @ExceptionHandler(CatalogueUnavailableException.class)
    public ProblemDetail handleCatalogueUnavailable(CatalogueUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problem.setType(URI.create(ERRORS_BASE_URI + "dependency-unavailable"));
        problem.setTitle("Service dépendant indisponible");
        return problem;
    }
}
