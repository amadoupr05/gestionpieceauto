package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.MagasinRepository;
import ci.globux.pieces.referentiel.entite.Magasin;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Magasins. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class MagasinService extends CrudService<Magasin, Long> {

    public MagasinService(MagasinRepository repository) {
        super(repository, repository, "id", List.of("code", "nom", "ville", "commune", "adresse", "telephone"));
    }
}
