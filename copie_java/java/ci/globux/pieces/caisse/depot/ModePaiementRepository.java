package ci.globux.pieces.caisse.depot;

import ci.globux.pieces.caisse.entite.ModePaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModePaiementRepository extends JpaRepository<ModePaiement, Long>, JpaSpecificationExecutor<ModePaiement> {
}
