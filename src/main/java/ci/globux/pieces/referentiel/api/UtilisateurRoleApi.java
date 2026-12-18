package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.UtilisateurRole;
import ci.globux.pieces.referentiel.service.UtilisateurRoleService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Rôles des utilisateurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/utilisateur-role")
public class UtilisateurRoleApi extends CrudApi<UtilisateurRole, Long> {

    public UtilisateurRoleApi(UtilisateurRoleService service) {
        super(service);
    }
}
