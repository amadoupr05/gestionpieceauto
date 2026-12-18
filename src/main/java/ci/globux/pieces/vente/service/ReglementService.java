package ci.globux.pieces.vente.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.vente.depot.ReglementRepository;
import ci.globux.pieces.vente.entite.Reglement;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Règlements clients. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ReglementService extends CrudService<Reglement, Long> {

    public ReglementService(ReglementRepository repository) {
        super(repository, repository, "id", List.of("numero", "referenceTransaction", "statut"));
    }
}
