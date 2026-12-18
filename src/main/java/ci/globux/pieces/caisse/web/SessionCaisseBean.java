package ci.globux.pieces.caisse.web;

import ci.globux.pieces.caisse.entite.Caisse;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.caisse.service.CaisseService;
import ci.globux.pieces.caisse.service.SessionCaisseService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Sessions de caisse — page /caisse/session_caisse.xhtml */
@Component("sessionCaisseBean")
@ViewScoped
public class SessionCaisseBean extends CrudBean<SessionCaisse, Long> {

    private final transient SessionCaisseService sessionCaisseService;
    private final transient CaisseService caisseService;
    private final transient UtilisateurService utilisateurService;

    public SessionCaisseBean(SessionCaisseService sessionCaisseService, CaisseService caisseService, UtilisateurService utilisateurService) {
        super(sessionCaisseService);
        this.sessionCaisseService = sessionCaisseService;
        this.caisseService = caisseService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected SessionCaisse creer() { return new SessionCaisse(); }

    public List<Caisse> completerCaisse(String requete) {
        return caisseService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return SessionCaisse.VALEURS_STATUT; }
}
