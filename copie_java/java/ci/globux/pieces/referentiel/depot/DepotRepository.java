package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Depot;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DepotRepository extends JpaRepository<Depot, Long>, JpaSpecificationExecutor<Depot> {
    List<Depot> findByMagasin_IdAndActifTrueOrderByIdAsc(Long magasinId);
}
