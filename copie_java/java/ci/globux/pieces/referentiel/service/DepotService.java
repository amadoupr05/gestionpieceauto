package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.DepotRepository;
import ci.globux.pieces.referentiel.entite.Depot;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Dépôts. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class DepotService extends CrudService<Depot, Long> {

    public DepotService(DepotRepository repository) {
        super(repository, repository, "id", List.of("code", "nom", "type"));
    }
}
