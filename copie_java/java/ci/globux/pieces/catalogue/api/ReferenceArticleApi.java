package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.ReferenceArticle;
import ci.globux.pieces.catalogue.service.ReferenceArticleService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Références (OEM / équivalences) (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/reference-article")
public class ReferenceArticleApi extends CrudApi<ReferenceArticle, Long> {

    public ReferenceArticleApi(ReferenceArticleService service) {
        super(service);
    }
}
