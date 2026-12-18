package ci.globux.pieces.vente.depot;

import ci.globux.pieces.vente.entite.Reglement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReglementRepository extends JpaRepository<Reglement, Long>, JpaSpecificationExecutor<Reglement> {
}
