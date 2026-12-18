package ci.globux.pieces.stock.depot;

import ci.globux.pieces.stock.entite.Transfert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TransfertRepository extends JpaRepository<Transfert, Long>, JpaSpecificationExecutor<Transfert> {
}
