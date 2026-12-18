package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.PrixArticle;
import ci.globux.pieces.catalogue.service.PrixArticleService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Prix des articles (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/prix-article")
public class PrixArticleApi extends CrudApi<PrixArticle, Long> {

    public PrixArticleApi(PrixArticleService service) {
        super(service);
    }
}
