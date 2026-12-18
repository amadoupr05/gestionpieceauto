package ci.globux.pieces.vente.depot;

import ci.globux.pieces.vente.entite.LigneDocumentVente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LigneDocumentVenteRepository extends JpaRepository<LigneDocumentVente, Long>, JpaSpecificationExecutor<LigneDocumentVente> {
    List<LigneDocumentVente> findByDocumentVente_IdOrderByIdAsc(Long documentVenteId);
}
