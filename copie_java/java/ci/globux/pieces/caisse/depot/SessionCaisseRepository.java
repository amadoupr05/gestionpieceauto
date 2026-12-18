package ci.globux.pieces.caisse.depot;

import ci.globux.pieces.caisse.entite.SessionCaisse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SessionCaisseRepository extends JpaRepository<SessionCaisse, Long>, JpaSpecificationExecutor<SessionCaisse> {
    Optional<SessionCaisse> findFirstByCaissier_IdAndStatutOrderByIdDesc(Long caissierId, String statut);
    boolean existsByCaisse_IdAndStatut(Long caisseId, String statut);
    List<SessionCaisse> findTop10ByCaissier_IdOrderByIdDesc(Long caissierId);
}
