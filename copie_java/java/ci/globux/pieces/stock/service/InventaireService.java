package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.InventaireRepository;
import ci.globux.pieces.stock.entite.Inventaire;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Inventaires. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class InventaireService extends CrudService<Inventaire, Long> {

    public InventaireService(InventaireRepository repository) {
        super(repository, repository, "id", List.of("numero", "type", "statut", "depot.code", "depot.nom"));
    }
}
