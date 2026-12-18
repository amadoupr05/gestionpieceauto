package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.stock.entite.LigneTransfert;
import ci.globux.pieces.stock.service.LigneTransfertService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Lignes de transferts (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/ligne-transfert")
public class LigneTransfertApi extends CrudApi<LigneTransfert, Long> {

    public LigneTransfertApi(LigneTransfertService service) {
        super(service);
    }
}
