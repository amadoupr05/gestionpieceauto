package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.depot.UtilisateurRepository;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service métier : Utilisateurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class UtilisateurService extends CrudService<Utilisateur, Long> {

    private final PasswordEncoder encodeur;

    public UtilisateurService(UtilisateurRepository repository, PasswordEncoder encodeur) {
        super(repository, repository, "id", List.of("nom", "prenom", "login", "telephone"));
        this.encodeur = encodeur;
    }

    /** Enregistre l'utilisateur en chiffrant (BCrypt) le nouveau mot de passe s'il est renseigné. */
    @Transactional
    public Utilisateur enregistrer(Utilisateur utilisateur, String nouveauMotDePasse) {
        if (nouveauMotDePasse != null && !nouveauMotDePasse.isBlank()) {
            if (nouveauMotDePasse.length() < 8) {
                throw new RegleMetierException("Le mot de passe doit contenir au moins 8 caractères.");
            }
            utilisateur.setMotDePasseHash(encodeur.encode(nouveauMotDePasse));
        }
        if (utilisateur.getMotDePasseHash() == null) {
            throw new RegleMetierException("Le mot de passe est obligatoire pour un nouvel utilisateur.");
        }
        return enregistrer(utilisateur);
    }
}
