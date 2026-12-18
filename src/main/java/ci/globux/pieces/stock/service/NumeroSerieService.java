package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.NumeroSerieRepository;
import ci.globux.pieces.stock.entite.NumeroSerie;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Numéros de série. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class NumeroSerieService extends CrudService<NumeroSerie, Long> {

    public NumeroSerieService(NumeroSerieRepository repository) {
        super(repository, repository, "id", List.of("numero", "statut"));
    }
}
