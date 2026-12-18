package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Societe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SocieteRepository extends JpaRepository<Societe, Long>, JpaSpecificationExecutor<Societe> {
}
