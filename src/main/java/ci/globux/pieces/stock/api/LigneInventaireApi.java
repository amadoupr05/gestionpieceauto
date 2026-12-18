package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.stock.entite.LigneInventaire;
import ci.globux.pieces.stock.service.LigneInventaireService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Lignes d'inventaires (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/ligne-inventaire")
public class LigneInventaireApi extends CrudApi<LigneInventaire, Long> {

    public LigneInventaireApi(LigneInventaireService service) {
        super(service);
    }
}
