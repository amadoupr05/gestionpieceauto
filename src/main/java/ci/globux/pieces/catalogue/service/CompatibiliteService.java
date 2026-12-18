package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.CompatibiliteRepository;
import ci.globux.pieces.catalogue.entite.Compatibilite;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Compatibilités pièces / véhicules. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class CompatibiliteService extends CrudService<Compatibilite, Long> {

    public CompatibiliteService(CompatibiliteRepository repository) {
        super(repository, repository, "id", List.of("position", "remarque"));
    }
}
