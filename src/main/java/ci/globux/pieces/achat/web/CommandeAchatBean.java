package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.achat.service.CommandeAchatService;
import ci.globux.pieces.achat.service.DossierImportService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.referentiel.service.DeviseService;
import ci.globux.pieces.tiers.entite.Fournisseur;
import ci.globux.pieces.tiers.service.FournisseurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Commandes fournisseurs — page /achat/commande_achat.xhtml */
@Component("commandeAchatBean")
@ViewScoped
public class CommandeAchatBean extends CrudBean<CommandeAchat, Long> {

    private final transient CommandeAchatService commandeAchatService;
    private final transient FournisseurService fournisseurService;
    private final transient DeviseService deviseService;
    private final transient DossierImportService dossierImportService;

    public CommandeAchatBean(CommandeAchatService commandeAchatService, FournisseurService fournisseurService, DeviseService deviseService, DossierImportService dossierImportService) {
        super(commandeAchatService);
        this.commandeAchatService = commandeAchatService;
        this.fournisseurService = fournisseurService;
        this.deviseService = deviseService;
        this.dossierImportService = dossierImportService;
    }

    @Override
    protected CommandeAchat creer() { return new CommandeAchat(); }

    public List<Fournisseur> completerFournisseur(String requete) {
        return fournisseurService.suggestions(requete);
    }

    public List<Devise> completerDevise(String requete) {
        return deviseService.suggestions(requete);
    }

    public List<DossierImport> completerDossierImport(String requete) {
        return dossierImportService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return CommandeAchat.VALEURS_STATUT; }
}
