package ci.globux.pieces.caisse.web;

import ci.globux.pieces.caisse.entite.MouvementCaisse;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.caisse.service.MouvementCaisseService;
import ci.globux.pieces.caisse.service.SessionCaisseService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Mouvements de caisse — page /caisse/mouvement_caisse.xhtml */
@Component("mouvementCaisseBean")
@ViewScoped
public class MouvementCaisseBean extends CrudBean<MouvementCaisse, Long> {

    private final transient MouvementCaisseService mouvementCaisseService;
    private final transient SessionCaisseService sessionCaisseService;
    private final transient UtilisateurService utilisateurService;

    public MouvementCaisseBean(MouvementCaisseService mouvementCaisseService, SessionCaisseService sessionCaisseService, UtilisateurService utilisateurService) {
        super(mouvementCaisseService);
        this.mouvementCaisseService = mouvementCaisseService;
        this.sessionCaisseService = sessionCaisseService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected MouvementCaisse creer() { return new MouvementCaisse(); }

    public List<SessionCaisse> completerSessionCaisse(String requete) {
        return sessionCaisseService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    public List<String> getValeursType() { return MouvementCaisse.VALEURS_TYPE; }
}
