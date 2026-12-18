package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.referentiel.service.DeviseService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Devises (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/devise")
public class DeviseApi extends CrudApi<Devise, String> {

    public DeviseApi(DeviseService service) {
        super(service);
    }
}
