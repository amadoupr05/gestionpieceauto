package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Taxe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaxeRepository extends JpaRepository<Taxe, Long>, JpaSpecificationExecutor<Taxe> {
}
