package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.EmplacementService;
import ci.globux.pieces.stock.entite.Stock;
import ci.globux.pieces.stock.service.StockService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Stocks — page /stock/stock.xhtml */
@Component("stockBean")
@ViewScoped
public class StockBean extends CrudBean<Stock, Long> {

    private final transient StockService stockService;
    private final transient ArticleService articleService;
    private final transient DepotService depotService;
    private final transient EmplacementService emplacementService;

    public StockBean(StockService stockService, ArticleService articleService, DepotService depotService, EmplacementService emplacementService) {
        super(stockService);
        this.stockService = stockService;
        this.articleService = articleService;
        this.depotService = depotService;
        this.emplacementService = emplacementService;
    }

    @Override
    protected Stock creer() { return new Stock(); }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }

    public List<Emplacement> completerEmplacement(String requete) {
        return emplacementService.suggestions(requete);
    }
}
