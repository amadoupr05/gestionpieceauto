package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Utilisateurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/utilisateur")
public class UtilisateurApi extends CrudApi<Utilisateur, Long> {

    public UtilisateurApi(UtilisateurService service) {
        super(service);
    }
}
