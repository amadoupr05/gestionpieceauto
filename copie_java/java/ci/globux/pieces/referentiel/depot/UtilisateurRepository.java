package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Utilisateur;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long>, JpaSpecificationExecutor<Utilisateur> {
    Optional<Utilisateur> findByLogin(String login);
}
