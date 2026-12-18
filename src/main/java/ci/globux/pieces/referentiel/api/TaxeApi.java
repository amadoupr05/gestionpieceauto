package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Taxe;
import ci.globux.pieces.referentiel.service.TaxeService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Taxes (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/taxe")
public class TaxeApi extends CrudApi<Taxe, Long> {

    public TaxeApi(TaxeService service) {
        super(service);
    }
}
