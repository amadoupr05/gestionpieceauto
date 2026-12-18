package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.TransfertRepository;
import ci.globux.pieces.stock.entite.Transfert;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Transferts entre dépôts. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class TransfertService extends CrudService<Transfert, Long> {

    public TransfertService(TransfertRepository repository) {
        super(repository, repository, "id", List.of("numero", "statut"));
    }
}
