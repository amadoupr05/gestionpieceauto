package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.LigneCommandeAchatRepository;
import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Lignes de commandes fournisseurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class LigneCommandeAchatService extends CrudService<LigneCommandeAchat, Long> {

    public LigneCommandeAchatService(LigneCommandeAchatRepository repository) {
        super(repository, repository, "id", List.of());
    }
}
