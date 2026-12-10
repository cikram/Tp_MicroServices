package ma.livreat.catalogue.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre de test : retarde chaque requête du délai fixé par la propriété
 * livreat.simulated-delay-ms (0 par défaut, donc inactif).
 * Il permet d'observer, côté Commande, l'effet d'un Catalogue lent.
 * À ne jamais activer en production.
 */
@Component
public class SlowdownFilter extends OncePerRequestFilter {

    private final long delayMs;

    public SlowdownFilter(@Value("${livreat.simulated-delay-ms:0}") long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);      // le thread Tomcat reste bloqué
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        filterChain.doFilter(request, response);
    }
}