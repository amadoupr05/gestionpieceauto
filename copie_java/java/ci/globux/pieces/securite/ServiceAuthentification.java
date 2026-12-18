package ci.globux.pieces.securite;

import ci.globux.pieces.referentiel.depot.UtilisateurRepository;
import ci.globux.pieces.referentiel.depot.UtilisateurRoleRepository;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Charge l'utilisateur et ses rôles (table utilisateur_role) lors de la connexion. */
@Service
public class ServiceAuthentification implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;
    private final UtilisateurRoleRepository roles;

    public ServiceAuthentification(UtilisateurRepository utilisateurs, UtilisateurRoleRepository roles) {
        this.utilisateurs = utilisateurs;
        this.roles = roles;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) {
        Utilisateur u = utilisateurs.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + login));
        List<GrantedAuthority> autorisations = roles.findByUtilisateur_Id(u.getId()).stream()
                .map(ur -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + ur.getRole().getCode()))
                .toList();
        return new UtilisateurConnecte(u.getId(), u.getLogin(), u.getMotDePasseHash(),
                Boolean.TRUE.equals(u.getActif()), autorisations);
    }
}
