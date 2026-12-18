package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.entite.MarquePiece;
import ci.globux.pieces.catalogue.entite.ReferenceArticle;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.catalogue.service.MarquePieceService;
import ci.globux.pieces.catalogue.service.ReferenceArticleService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Références (OEM / équivalences) — page /catalogue/reference_article.xhtml */
@Component("referenceArticleBean")
@ViewScoped
public class ReferenceArticleBean extends CrudBean<ReferenceArticle, Long> {

    private final transient ReferenceArticleService referenceArticleService;
    private final transient ArticleService articleService;
    private final transient MarquePieceService marquePieceService;

    public ReferenceArticleBean(ReferenceArticleService referenceArticleService, ArticleService articleService, MarquePieceService marquePieceService) {
        super(referenceArticleService);
        this.referenceArticleService = referenceArticleService;
        this.articleService = articleService;
        this.marquePieceService = marquePieceService;
    }

    @Override
    protected ReferenceArticle creer() { return new ReferenceArticle(); }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<MarquePiece> completerMarquePiece(String requete) {
        return marquePieceService.suggestions(requete);
    }

    public List<String> getValeursType() { return ReferenceArticle.VALEURS_TYPE; }
}
