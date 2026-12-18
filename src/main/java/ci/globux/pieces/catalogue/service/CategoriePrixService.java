package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.CategoriePrixRepository;
import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Catégories de prix. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class CategoriePrixService extends CrudService<CategoriePrix, Long> {

    public CategoriePrixService(CategoriePrixRepository repository) {
        super(repository, repository, "id", List.of("code", "libelle"));
    }
}
