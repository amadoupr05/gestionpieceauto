package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.LigneReceptionRepository;
import ci.globux.pieces.achat.entite.LigneReception;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Lignes de réceptions. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class LigneReceptionService extends CrudService<LigneReception, Long> {

    public LigneReceptionService(LigneReceptionRepository repository) {
        super(repository, repository, "id", List.of());
    }
}
