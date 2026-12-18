package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.MarqueVehicule;
import ci.globux.pieces.catalogue.service.MarqueVehiculeService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Marques de véhicules (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/marque-vehicule")
public class MarqueVehiculeApi extends CrudApi<MarqueVehicule, Long> {

    public MarqueVehiculeApi(MarqueVehiculeService service) {
        super(service);
    }
}
