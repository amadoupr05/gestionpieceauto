package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.StockRepository;
import ci.globux.pieces.stock.entite.Stock;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Stocks. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class StockService extends CrudService<Stock, Long> {

    public StockService(StockRepository repository) {
        super(repository, repository, "id", List.of(
                "article.referenceInterne", "article.designation", "article.codeBarre",
                "depot.code", "depot.nom", "emplacement.code"));
    }
}
