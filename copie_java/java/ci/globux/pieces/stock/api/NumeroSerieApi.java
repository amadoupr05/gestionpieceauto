package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.stock.entite.NumeroSerie;
import ci.globux.pieces.stock.service.NumeroSerieService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Numéros de série (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/numero-serie")
public class NumeroSerieApi extends CrudApi<NumeroSerie, Long> {

    public NumeroSerieApi(NumeroSerieService service) {
        super(service);
    }
}
