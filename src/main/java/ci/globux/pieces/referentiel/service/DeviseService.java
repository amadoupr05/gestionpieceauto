package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.DeviseRepository;
import ci.globux.pieces.referentiel.entite.Devise;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Devises. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class DeviseService extends CrudService<Devise, String> {

    public DeviseService(DeviseRepository repository) {
        super(repository, repository, "code", List.of("code", "libelle"));
    }
}
