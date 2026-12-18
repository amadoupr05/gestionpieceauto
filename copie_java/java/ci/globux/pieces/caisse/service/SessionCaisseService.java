package ci.globux.pieces.caisse.service;

import ci.globux.pieces.caisse.depot.SessionCaisseRepository;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Sessions de caisse. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class SessionCaisseService extends CrudService<SessionCaisse, Long> {

    public SessionCaisseService(SessionCaisseRepository repository) {
        super(repository, repository, "id", List.of("statut"));
    }
}
