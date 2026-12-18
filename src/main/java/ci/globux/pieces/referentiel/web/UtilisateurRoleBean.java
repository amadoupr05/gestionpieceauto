package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Role;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.entite.UtilisateurRole;
import ci.globux.pieces.referentiel.service.MagasinService;
import ci.globux.pieces.referentiel.service.RoleService;
import ci.globux.pieces.referentiel.service.UtilisateurRoleService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Rôles des utilisateurs — page /referentiel/utilisateur_role.xhtml */
@Component("utilisateurRoleBean")
@ViewScoped
public class UtilisateurRoleBean extends CrudBean<UtilisateurRole, Long> {

    private final transient UtilisateurRoleService utilisateurRoleService;
    private final transient UtilisateurService utilisateurService;
    private final transient RoleService roleService;
    private final transient MagasinService magasinService;

    public UtilisateurRoleBean(UtilisateurRoleService utilisateurRoleService, UtilisateurService utilisateurService, RoleService roleService, MagasinService magasinService) {
        super(utilisateurRoleService);
        this.utilisateurRoleService = utilisateurRoleService;
        this.utilisateurService = utilisateurService;
        this.roleService = roleService;
        this.magasinService = magasinService;
    }

    @Override
    protected UtilisateurRole creer() { return new UtilisateurRole(); }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    public List<Role> completerRole(String requete) {
        return roleService.suggestions(requete);
    }

    public List<Magasin> completerMagasin(String requete) {
        return magasinService.suggestions(requete);
    }
}
