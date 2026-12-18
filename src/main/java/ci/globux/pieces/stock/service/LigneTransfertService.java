package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.LigneTransfertRepository;
import ci.globux.pieces.stock.entite.LigneTransfert;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Lignes de transferts. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class LigneTransfertService extends CrudService<LigneTransfert, Long> {

    public LigneTransfertService(LigneTransfertRepository repository) {
        super(repository, repository, "id", List.of());
    }
}
