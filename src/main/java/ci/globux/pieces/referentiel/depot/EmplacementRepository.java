package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Emplacement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmplacementRepository extends JpaRepository<Emplacement, Long>, JpaSpecificationExecutor<Emplacement> {
}
