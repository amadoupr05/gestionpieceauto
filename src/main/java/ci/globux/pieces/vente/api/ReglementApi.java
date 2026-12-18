package ci.globux.pieces.vente.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.vente.entite.Reglement;
import ci.globux.pieces.vente.service.ReglementService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Règlements clients (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/reglement")
public class ReglementApi extends CrudApi<Reglement, Long> {

    public ReglementApi(ReglementService service) {
        super(service);
    }
}
