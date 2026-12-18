package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.CommandeAchatRepository;
import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Commandes fournisseurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class CommandeAchatService extends CrudService<CommandeAchat, Long> {

    public CommandeAchatService(CommandeAchatRepository repository) {
        super(repository, repository, "id", List.of("numero", "statut"));
    }
}
