package ci.globux.pieces.caisse.api;

import ci.globux.pieces.caisse.entite.Caisse;
import ci.globux.pieces.caisse.service.CaisseService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Caisses (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/caisse")
public class CaisseApi extends CrudApi<Caisse, Long> {

    public CaisseApi(CaisseService service) {
        super(service);
    }
}
