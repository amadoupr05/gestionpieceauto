package ci.globux.pieces.tiers.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.tiers.entite.VehiculeClient;
import ci.globux.pieces.tiers.service.VehiculeClientService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Véhicules des clients (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/vehicule-client")
public class VehiculeClientApi extends CrudApi<VehiculeClient, Long> {

    public VehiculeClientApi(VehiculeClientService service) {
        super(service);
    }
}
