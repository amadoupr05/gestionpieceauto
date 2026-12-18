package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.catalogue.entite.PrixArticle;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.catalogue.service.CategoriePrixService;
import ci.globux.pieces.catalogue.service.PrixArticleService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Prix des articles — page /catalogue/prix_article.xhtml */
@Component("prixArticleBean")
@ViewScoped
public class PrixArticleBean extends CrudBean<PrixArticle, Long> {

    private final transient PrixArticleService prixArticleService;
    private final transient ArticleService articleService;
    private final transient CategoriePrixService categoriePrixService;

    public PrixArticleBean(PrixArticleService prixArticleService, ArticleService articleService, CategoriePrixService categoriePrixService) {
        super(prixArticleService);
        this.prixArticleService = prixArticleService;
        this.articleService = articleService;
        this.categoriePrixService = categoriePrixService;
    }

    @Override
    protected PrixArticle creer() { return new PrixArticle(); }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<CategoriePrix> completerCategoriePrix(String requete) {
        return categoriePrixService.suggestions(requete);
    }
}
