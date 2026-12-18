package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.MarqueVehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MarqueVehiculeRepository extends JpaRepository<MarqueVehicule, Long>, JpaSpecificationExecutor<MarqueVehicule> {
}
