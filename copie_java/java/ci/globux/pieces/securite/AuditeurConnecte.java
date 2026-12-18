package ci.globux.pieces.securite;

import java.util.Optional;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Fournit l'identifiant de l'utilisateur connecté pour created_by / updated_by et le journal d'audit. */
@Component("auditeurConnecte")
public class AuditeurConnecte implements AuditorAware<Long> {

    @Override
    public Optional<Long> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UtilisateurConnecte u) {
            return Optional.of(u.getId());
        }
        return Optional.empty();
    }
}
