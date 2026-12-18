package ci.globux.pieces.stock.depot;

import ci.globux.pieces.stock.entite.LigneTransfert;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LigneTransfertRepository extends JpaRepository<LigneTransfert, Long>, JpaSpecificationExecutor<LigneTransfert> {
    List<LigneTransfert> findByTransfert_IdOrderByIdAsc(Long transfertId);
}
