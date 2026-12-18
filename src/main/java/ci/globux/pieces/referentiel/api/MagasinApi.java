package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.service.MagasinService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Magasins (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/magasin")
public class MagasinApi extends CrudApi<Magasin, Long> {

    public MagasinApi(MagasinService service) {
        super(service);
    }
}
