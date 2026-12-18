package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.LectureApi;
import ci.globux.pieces.stock.entite.MouvementStock;
import ci.globux.pieces.stock.service.MouvementStockService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Mouvements de stock (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/mouvement-stock")
public class MouvementStockApi extends LectureApi<MouvementStock, Long> {

    public MouvementStockApi(MouvementStockService service) {
        super(service);
    }
}
