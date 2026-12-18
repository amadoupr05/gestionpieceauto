package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.ArticleRepository;
import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Articles. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ArticleService extends CrudService<Article, Long> {

    public ArticleService(ArticleRepository repository) {
        super(repository, repository, "id", List.of("referenceInterne", "designation", "etat", "unite", "codeBarre", "photo"));
    }
}
