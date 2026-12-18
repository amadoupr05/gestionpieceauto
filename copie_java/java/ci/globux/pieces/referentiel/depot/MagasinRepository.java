package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Magasin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MagasinRepository extends JpaRepository<Magasin, Long>, JpaSpecificationExecutor<Magasin> {
}
