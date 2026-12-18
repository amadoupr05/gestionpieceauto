package ci.globux.pieces.securite;

import ci.globux.pieces.referentiel.depot.UtilisateurRepository;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Accès à l'utilisateur connecté (entité) et à ses rôles. */
@Service
public class UtilisateurCourant {

    private final AuditeurConnecte auditeur;
    private final UtilisateurRepository utilisateurs;

    public UtilisateurCourant(AuditeurConnecte auditeur, UtilisateurRepository utilisateurs) {
        this.auditeur = auditeur;
        this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public Optional<Utilisateur> utilisateur() {
        return auditeur.getCurrentAuditor().flatMap(utilisateurs::findById);
    }

    /** Vrai si l'utilisateur connecté possède l'un des rôles (codes de la table role, ex. « GERANT »). */
    public boolean aUnRole(String... roles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        Set<String> attendus = Set.of(roles);
        return auth.getAuthorities().stream()
                .anyMatch(a -> attendus.contains(a.getAuthority().replaceFirst("^ROLE_", "")));
    }
}
