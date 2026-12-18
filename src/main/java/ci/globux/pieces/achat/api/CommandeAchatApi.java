package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.service.CommandeAchatService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Commandes fournisseurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/commande-achat")
public class CommandeAchatApi extends CrudApi<CommandeAchat, Long> {

    public CommandeAchatApi(CommandeAchatService service) {
        super(service);
    }
}
