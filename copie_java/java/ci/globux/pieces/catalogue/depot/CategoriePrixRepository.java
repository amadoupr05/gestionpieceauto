package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.CategoriePrix;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CategoriePrixRepository extends JpaRepository<CategoriePrix, Long>, JpaSpecificationExecutor<CategoriePrix> {
    Optional<CategoriePrix> findByCode(String code);
}
