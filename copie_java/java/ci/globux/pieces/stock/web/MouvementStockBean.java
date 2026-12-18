package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.EmplacementService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import ci.globux.pieces.stock.entite.MouvementStock;
import ci.globux.pieces.stock.service.MouvementStockService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Mouvements de stock — page /stock/mouvement_stock.xhtml */
@Component("mouvementStockBean")
@ViewScoped
public class MouvementStockBean extends CrudBean<MouvementStock, Long> {

    private final transient MouvementStockService mouvementStockService;
    private final transient ArticleService articleService;
    private final transient DepotService depotService;
    private final transient EmplacementService emplacementService;
    private final transient UtilisateurService utilisateurService;

    public MouvementStockBean(MouvementStockService mouvementStockService, ArticleService articleService, DepotService depotService, EmplacementService emplacementService, UtilisateurService utilisateurService) {
        super(mouvementStockService);
        this.mouvementStockService = mouvementStockService;
        this.articleService = articleService;
        this.depotService = depotService;
        this.emplacementService = emplacementService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected MouvementStock creer() { return new MouvementStock(); }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }

    public List<Emplacement> completerEmplacement(String requete) {
        return emplacementService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    public List<String> getValeursType() { return MouvementStock.VALEURS_TYPE; }

    @Override
    public boolean isModifiable() { return false; }

    @Override
    public boolean isSupprimable() { return false; }
}
