package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.LigneReception;
import ci.globux.pieces.achat.service.LigneReceptionService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Lignes de réceptions (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/ligne-reception")
public class LigneReceptionApi extends CrudApi<LigneReception, Long> {

    public LigneReceptionApi(LigneReceptionService service) {
        super(service);
    }
}
