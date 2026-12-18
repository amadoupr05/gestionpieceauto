package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Articles (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/article")
public class ArticleApi extends CrudApi<Article, Long> {

    public ArticleApi(ArticleService service) {
        super(service);
    }
}
