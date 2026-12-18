package ci.globux.pieces.vente.depot;

import ci.globux.pieces.vente.entite.AffectationReglement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AffectationReglementRepository extends JpaRepository<AffectationReglement, Long>, JpaSpecificationExecutor<AffectationReglement> {
    List<AffectationReglement> findByDocumentVente_IdOrderByIdAsc(Long documentVenteId);
}
