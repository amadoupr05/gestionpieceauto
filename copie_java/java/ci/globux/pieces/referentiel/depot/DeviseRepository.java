package ci.globux.pieces.referentiel.depot;

import ci.globux.pieces.referentiel.entite.Devise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DeviseRepository extends JpaRepository<Devise, String>, JpaSpecificationExecutor<Devise> {
}
