package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.stock.entite.Transfert;
import ci.globux.pieces.stock.service.TransfertService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Transferts entre dépôts (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/transfert")
public class TransfertApi extends CrudApi<Transfert, Long> {

    public TransfertApi(TransfertService service) {
        super(service);
    }
}
