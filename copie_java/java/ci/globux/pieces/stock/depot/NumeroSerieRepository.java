package ci.globux.pieces.stock.depot;

import ci.globux.pieces.stock.entite.NumeroSerie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NumeroSerieRepository extends JpaRepository<NumeroSerie, Long>, JpaSpecificationExecutor<NumeroSerie> {
}
