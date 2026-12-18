package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.stock.entite.NumeroSerie;
import ci.globux.pieces.stock.service.NumeroSerieService;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import ci.globux.pieces.vente.service.LigneDocumentVenteService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Numéros de série — page /stock/numero_serie.xhtml */
@Component("numeroSerieBean")
@ViewScoped
public class NumeroSerieBean extends CrudBean<NumeroSerie, Long> {

    private final transient NumeroSerieService numeroSerieService;
    private final transient ArticleService articleService;
    private final transient DepotService depotService;
    private final transient LigneDocumentVenteService ligneDocumentVenteService;

    public NumeroSerieBean(NumeroSerieService numeroSerieService, ArticleService articleService, DepotService depotService, LigneDocumentVenteService ligneDocumentVenteService) {
        super(numeroSerieService);
        this.numeroSerieService = numeroSerieService;
        this.articleService = articleService;
        this.depotService = depotService;
        this.ligneDocumentVenteService = ligneDocumentVenteService;
    }

    @Override
    protected NumeroSerie creer() { return new NumeroSerie(); }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }

    public List<LigneDocumentVente> completerLigneDocumentVente(String requete) {
        return ligneDocumentVenteService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return NumeroSerie.VALEURS_STATUT; }
}
