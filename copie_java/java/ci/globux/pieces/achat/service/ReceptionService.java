package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.ReceptionRepository;
import ci.globux.pieces.achat.entite.Reception;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Réceptions fournisseurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ReceptionService extends CrudService<Reception, Long> {

    public ReceptionService(ReceptionRepository repository) {
        super(repository, repository, "id", List.of("numero", "statut"));
    }
}
