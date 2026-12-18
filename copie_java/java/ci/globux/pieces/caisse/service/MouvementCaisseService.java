package ci.globux.pieces.caisse.service;

import ci.globux.pieces.caisse.depot.MouvementCaisseRepository;
import ci.globux.pieces.caisse.entite.MouvementCaisse;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Mouvements de caisse. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class MouvementCaisseService extends CrudService<MouvementCaisse, Long> {

    public MouvementCaisseService(MouvementCaisseRepository repository) {
        super(repository, repository, "id", List.of("type", "motif"));
    }
}
