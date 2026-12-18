package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.achat.service.LigneCommandeAchatService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Lignes de commandes fournisseurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/ligne-commande-achat")
public class LigneCommandeAchatApi extends CrudApi<LigneCommandeAchat, Long> {

    public LigneCommandeAchatApi(LigneCommandeAchatService service) {
        super(service);
    }
}
