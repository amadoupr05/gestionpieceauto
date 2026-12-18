package ci.globux.pieces.stock.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.stock.entite.Stock;
import ci.globux.pieces.stock.service.StockService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Stocks (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/stock")
public class StockApi extends CrudApi<Stock, Long> {

    public StockApi(StockService service) {
        super(service);
    }
}
