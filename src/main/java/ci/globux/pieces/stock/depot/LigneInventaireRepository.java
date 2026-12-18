package ci.globux.pieces.stock.depot;

import ci.globux.pieces.stock.entite.LigneInventaire;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LigneInventaireRepository extends JpaRepository<LigneInventaire, Long>, JpaSpecificationExecutor<LigneInventaire> {
    List<LigneInventaire> findByInventaire_IdOrderByIdAsc(Long inventaireId);
}
