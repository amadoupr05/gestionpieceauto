package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.ReferenceArticleRepository;
import ci.globux.pieces.catalogue.entite.ReferenceArticle;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Références (OEM / équivalences). Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ReferenceArticleService extends CrudService<ReferenceArticle, Long> {

    public ReferenceArticleService(ReferenceArticleRepository repository) {
        super(repository, repository, "id", List.of("type", "reference", "referenceNormalisee"));
    }
}
