package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.PrixArticleRepository;
import ci.globux.pieces.catalogue.entite.PrixArticle;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Prix des articles. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class PrixArticleService extends CrudService<PrixArticle, Long> {

    public PrixArticleService(PrixArticleRepository repository) {
        super(repository, repository, "id", List.of(
                "article.referenceInterne", "article.designation", "article.codeBarre",
                "categoriePrix.code", "categoriePrix.libelle"));
    }
}
