package ci.globux.pieces.achat.depot;

import ci.globux.pieces.achat.entite.LigneReception;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LigneReceptionRepository extends JpaRepository<LigneReception, Long>, JpaSpecificationExecutor<LigneReception> {
    List<LigneReception> findByReception_IdOrderByIdAsc(Long receptionId);
}
