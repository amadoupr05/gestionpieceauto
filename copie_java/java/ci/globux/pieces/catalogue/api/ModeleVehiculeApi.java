package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import ci.globux.pieces.catalogue.service.ModeleVehiculeService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Modèles de véhicules (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/modele-vehicule")
public class ModeleVehiculeApi extends CrudApi<ModeleVehicule, Long> {

    public ModeleVehiculeApi(ModeleVehiculeService service) {
        super(service);
    }
}
