package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModeleVehiculeRepository extends JpaRepository<ModeleVehicule, Long>, JpaSpecificationExecutor<ModeleVehicule> {
}
