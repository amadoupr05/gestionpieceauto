package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.Compatibilite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CompatibiliteRepository extends JpaRepository<Compatibilite, Long>, JpaSpecificationExecutor<Compatibilite> {
}
