package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.Reception;
import ci.globux.pieces.achat.service.CommandeAchatService;
import ci.globux.pieces.achat.service.ReceptionService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Réceptions fournisseurs — page /achat/reception.xhtml */
@Component("receptionBean")
@ViewScoped
public class ReceptionBean extends CrudBean<Reception, Long> {

    private final transient ReceptionService receptionService;
    private final transient CommandeAchatService commandeAchatService;
    private final transient DepotService depotService;
    private final transient UtilisateurService utilisateurService;

    public ReceptionBean(ReceptionService receptionService, CommandeAchatService commandeAchatService, DepotService depotService, UtilisateurService utilisateurService) {
        super(receptionService);
        this.receptionService = receptionService;
        this.commandeAchatService = commandeAchatService;
        this.depotService = depotService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected Reception creer() { return new Reception(); }

    public List<CommandeAchat> completerCommandeAchat(String requete) {
        return commandeAchatService.suggestions(requete);
    }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return Reception.VALEURS_STATUT; }
}
