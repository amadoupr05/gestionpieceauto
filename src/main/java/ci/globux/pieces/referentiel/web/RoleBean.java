package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Role;
import ci.globux.pieces.referentiel.service.RoleService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Rôles — page /referentiel/role.xhtml */
@Component("roleBean")
@ViewScoped
public class RoleBean extends CrudBean<Role, Long> {

    private final transient RoleService roleService;

    public RoleBean(RoleService roleService) {
        super(roleService);
        this.roleService = roleService;
    }

    @Override
    protected Role creer() { return new Role(); }

}
