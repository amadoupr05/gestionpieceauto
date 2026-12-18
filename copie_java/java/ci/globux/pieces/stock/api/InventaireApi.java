package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.stock.entite.Inventaire;
import ci.globux.pieces.stock.service.InventaireService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Inventaires (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/inventaire")
public class InventaireApi extends CrudApi<Inventaire, Long> {

    public InventaireApi(InventaireService service) {
        super(service);
    }
}
