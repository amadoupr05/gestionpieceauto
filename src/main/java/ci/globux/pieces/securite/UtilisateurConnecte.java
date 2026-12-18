package ci.globux.pieces.securite;

import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

/** Utilisateur authentifié, avec son identifiant en base (utilisé pour l'audit). */
public class UtilisateurConnecte extends User {

    private final Long id;

    public UtilisateurConnecte(Long id, String login, String motDePasseHash, boolean actif,
                               Collection<? extends GrantedAuthority> roles) {
        super(login, motDePasseHash, actif, true, true, true, roles);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
