package ci.globux.pieces.securite;

import ci.globux.pieces.referentiel.depot.RoleRepository;
import ci.globux.pieces.referentiel.depot.UtilisateurRepository;
import ci.globux.pieces.referentiel.depot.UtilisateurRoleRepository;
import ci.globux.pieces.referentiel.entite.Role;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.entite.UtilisateurRole;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Au premier démarrage (aucun utilisateur), crée le compte « admin » avec le rôle ADMIN. */
@Component
public class DonneesInitiales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesInitiales.class);

    private final UtilisateurRepository utilisateurs;
    private final RoleRepository roles;
    private final UtilisateurRoleRepository utilisateurRoles;
    private final PasswordEncoder encodeur;

    @Value("${app.admin.mot-de-passe-initial}")
    private String motDePasseInitial;

    public DonneesInitiales(UtilisateurRepository utilisateurs, RoleRepository roles,
                            UtilisateurRoleRepository utilisateurRoles, PasswordEncoder encodeur) {
        this.utilisateurs = utilisateurs;
        this.roles = roles;
        this.utilisateurRoles = utilisateurRoles;
        this.encodeur = encodeur;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurs.count() > 0) {
            return;
        }
        Utilisateur admin = new Utilisateur();
        admin.setNom("Administrateur");
        admin.setLogin("admin");
        admin.setMotDePasseHash(encodeur.encode(motDePasseInitial));
        admin.setPlafondRemisePct(new BigDecimal("100"));
        utilisateurs.save(admin);

        Role roleAdmin = roles.findByCode("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Le rôle ADMIN est absent de la table role."));
        UtilisateurRole attribution = new UtilisateurRole();
        attribution.setUtilisateur(admin);
        attribution.setRole(roleAdmin);
        utilisateurRoles.save(attribution);
        LOG.warn("Compte « admin » créé avec le mot de passe initial : changez-le dès la première connexion.");
    }
}
