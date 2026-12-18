package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.Reception;
import ci.globux.pieces.achat.service.ReceptionService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Réceptions fournisseurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/reception")
public class ReceptionApi extends CrudApi<Reception, Long> {

    public ReceptionApi(ReceptionService service) {
        super(service);
    }
}
