package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.service.DepotService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Dépôts (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/depot")
public class DepotApi extends CrudApi<Depot, Long> {

    public DepotApi(DepotService service) {
        super(service);
    }
}
