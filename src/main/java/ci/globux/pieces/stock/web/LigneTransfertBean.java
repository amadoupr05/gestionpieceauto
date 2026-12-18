package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.stock.entite.LigneTransfert;
import ci.globux.pieces.stock.entite.Transfert;
import ci.globux.pieces.stock.service.LigneTransfertService;
import ci.globux.pieces.stock.service.TransfertService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Lignes de transferts — page /stock/ligne_transfert.xhtml */
@Component("ligneTransfertBean")
@ViewScoped
public class LigneTransfertBean extends CrudBean<LigneTransfert, Long> {

    private final transient LigneTransfertService ligneTransfertService;
    private final transient TransfertService transfertService;
    private final transient ArticleService articleService;

    public LigneTransfertBean(LigneTransfertService ligneTransfertService, TransfertService transfertService, ArticleService articleService) {
        super(ligneTransfertService);
        this.ligneTransfertService = ligneTransfertService;
        this.transfertService = transfertService;
        this.articleService = articleService;
    }

    @Override
    protected LigneTransfert creer() { return new LigneTransfert(); }

    public List<Transfert> completerTransfert(String requete) {
        return transfertService.suggestions(requete);
    }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }
}
