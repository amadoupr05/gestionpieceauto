package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.EmplacementRepository;
import ci.globux.pieces.referentiel.entite.Emplacement;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Emplacements. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class EmplacementService extends CrudService<Emplacement, Long> {

    public EmplacementService(EmplacementRepository repository) {
        super(repository, repository, "id", List.of("code", "allee", "rayon", "etagere", "codeBarre"));
    }
}
