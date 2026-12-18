package ci.globux.pieces.securite;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.WebInvocationPrivilegeEvaluator;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * Droits d'affichage du menu : une entrée n'est visible que si l'utilisateur connecté a le droit d'ouvrir la page.
 * Les règles ne sont pas dupliquées : on interroge directement celles de {@link SecurityConfig}.
 *
 * Utilisation dans les pages : #{droits.acces('/stock/stock.xhtml')}
 *                             #{droits.unParmi('/stock/stock.xhtml,/stock/transfert.xhtml')}
 */
@Component("droits")
@RequestScope
public class DroitsMenu {

    private final WebInvocationPrivilegeEvaluator evaluateur;
    private final Map<String, Boolean> cache = new HashMap<>();

    public DroitsMenu(WebInvocationPrivilegeEvaluator evaluateur) {
        this.evaluateur = evaluateur;
    }

    /** L'utilisateur connecté peut-il ouvrir cette page ? (chemin sans le contexte, ex. « /vente/reglement.xhtml »). */
    public boolean acces(String page) {
        return cache.computeIfAbsent(page, p -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            return auth != null && auth.isAuthenticated() && evaluateur.isAllowed(p, auth);
        });
    }

    /** Vrai si au moins une des pages (séparées par des virgules) est accessible : sert à masquer une rubrique vide. */
    public boolean unParmi(String pages) {
        return Arrays.stream(pages.split(","))
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .anyMatch(this::acces);
    }
}
