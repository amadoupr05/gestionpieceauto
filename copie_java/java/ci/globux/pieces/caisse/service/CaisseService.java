package ci.globux.pieces.caisse.service;

import ci.globux.pieces.caisse.depot.CaisseRepository;
import ci.globux.pieces.caisse.entite.Caisse;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Caisses. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class CaisseService extends CrudService<Caisse, Long> {

    public CaisseService(CaisseRepository repository) {
        super(repository, repository, "id", List.of("nom"));
    }
}
