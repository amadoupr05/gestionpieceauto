package ci.globux.pieces.tiers.depot;

import ci.globux.pieces.tiers.entite.VehiculeClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VehiculeClientRepository extends JpaRepository<VehiculeClient, Long>, JpaSpecificationExecutor<VehiculeClient> {
}
