package ci.globux.pieces.achat.depot;

import ci.globux.pieces.achat.entite.FactureFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FactureFournisseurRepository extends JpaRepository<FactureFournisseur, Long>, JpaSpecificationExecutor<FactureFournisseur> {
}
