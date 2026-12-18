package ci.globux.pieces.stock.depot;

import ci.globux.pieces.stock.entite.Inventaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InventaireRepository extends JpaRepository<Inventaire, Long>, JpaSpecificationExecutor<Inventaire> {
}
