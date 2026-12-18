package ci.globux.pieces.caisse.api;

import ci.globux.pieces.caisse.entite.MouvementCaisse;
import ci.globux.pieces.caisse.service.MouvementCaisseService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Mouvements de caisse (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/mouvement-caisse")
public class MouvementCaisseApi extends CrudApi<MouvementCaisse, Long> {

    public MouvementCaisseApi(MouvementCaisseService service) {
        super(service);
    }
}
