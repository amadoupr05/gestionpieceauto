package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.Famille;
import ci.globux.pieces.catalogue.service.FamilleService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Familles de pièces (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/famille")
public class FamilleApi extends CrudApi<Famille, Long> {

    public FamilleApi(FamilleService service) {
        super(service);
    }
}
