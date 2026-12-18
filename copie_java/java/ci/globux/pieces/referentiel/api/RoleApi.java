package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Role;
import ci.globux.pieces.referentiel.service.RoleService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Rôles (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/role")
public class RoleApi extends CrudApi<Role, Long> {

    public RoleApi(RoleService service) {
        super(service);
    }
}
