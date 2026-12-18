package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.MouvementStockRepository;
import ci.globux.pieces.stock.entite.MouvementStock;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Mouvements de stock. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class MouvementStockService extends CrudService<MouvementStock, Long> {

    public MouvementStockService(MouvementStockRepository repository) {
        super(repository, repository, "id", List.of("type", "documentType", "motif"));
    }
}
