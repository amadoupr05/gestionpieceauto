package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.FamilleRepository;
import ci.globux.pieces.catalogue.entite.Famille;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Familles de pièces. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class FamilleService extends CrudService<Famille, Long> {

    public FamilleService(FamilleRepository repository) {
        super(repository, repository, "id", List.of("code", "libelle"));
    }
}
