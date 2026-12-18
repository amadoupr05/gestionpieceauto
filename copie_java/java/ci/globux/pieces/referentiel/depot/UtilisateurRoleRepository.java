package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.UtilisateurRole;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UtilisateurRoleRepository extends JpaRepository<UtilisateurRole, Long>, JpaSpecificationExecutor<UtilisateurRole> {
    List<UtilisateurRole> findByUtilisateur_Id(Long utilisateurId);
}
