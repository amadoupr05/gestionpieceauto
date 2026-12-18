package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.achat.service.CommandeAchatSaisieService;
import ci.globux.pieces.achat.service.CommandeAchatService;
import ci.globux.pieces.achat.service.DossierImportService;
import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.referentiel.service.DeviseService;
import ci.globux.pieces.tiers.entite.Fournisseur;
import ci.globux.pieces.tiers.service.FournisseurService;
import jakarta.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Page /achat/commande_achat.xhtml : liste des commandes fournisseurs, puis saisie de l'en-tête et des lignes. */
@Component("commandeAchatSaisieBean")
@ViewScoped
public class CommandeAchatSaisieBean extends CrudBean<CommandeAchat, Long> {

    private final transient CommandeAchatService commandeAchatService;
    private final transient CommandeAchatSaisieService saisie;
    private final transient ArticleService articleService;
    private final transient FournisseurService fournisseurService;
    private final transient DeviseService deviseService;
    private final transient DossierImportService dossierImportService;

    private boolean enEdition;
    private CommandeAchat commande;
    private List<LigneCommandeAchat> lignes = new ArrayList<>();
    private List<LigneCommandeAchat> supprimees = new ArrayList<>();

    public CommandeAchatSaisieBean(CommandeAchatService commandeAchatService, CommandeAchatSaisieService saisie,
                                   ArticleService articleService, FournisseurService fournisseurService,
                                   DeviseService deviseService, DossierImportService dossierImportService) {
        super(commandeAchatService);
        this.commandeAchatService = commandeAchatService;
        this.saisie = saisie;
        this.articleService = articleService;
        this.fournisseurService = fournisseurService;
        this.deviseService = deviseService;
        this.dossierImportService = dossierImportService;
    }

    @Override
    protected CommandeAchat creer() {
        return new CommandeAchat();
    }

    public void nouvelleCommande() {
        commande = saisie.nouvelle();
        lignes = new ArrayList<>();
        supprimees = new ArrayList<>();
        lignes.add(saisie.nouvelleLigne());
        enEdition = true;
    }

    public void ouvrir(CommandeAchat c) {
        commande = commandeAchatService.trouver(c.getId()).orElse(c);
        lignes = saisie.lignesDe(commande);
        supprimees = new ArrayList<>();
        enEdition = true;
    }

    public void fermer() {
        enEdition = false;
        commande = null;
    }

    public void ajouterLigne() {
        lignes.add(saisie.nouvelleLigne());
    }

    public void retirerLigne(LigneCommandeAchat l) {
        lignes.remove(l);
        supprimees.add(l);
    }

    public void fournisseurChoisi() {
        saisie.appliquerFournisseur(commande);
    }

    public void deviseChoisie() {
        saisie.appliquerDevise(commande);
    }

    public BigDecimal montant(LigneCommandeAchat l) {
        return CommandeAchatSaisieService.montant(l);
    }

    public void enregistrerCommande() {
        try {
            commande = saisie.enregistrer(commande, lignes, supprimees);
            lignes = saisie.lignesDe(commande);
            supprimees = new ArrayList<>();
            Messages.info("Commande " + commande.getNumero() + " enregistrée.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public BigDecimal getTotal() {
        return CommandeAchatSaisieService.total(lignes);
    }

    /** Contre-valeur en francs CFA (total × taux de change). */
    public BigDecimal getTotalXof() {
        BigDecimal taux = commande == null || commande.getTauxChange() == null ? BigDecimal.ONE : commande.getTauxChange();
        return getTotal().multiply(taux).setScale(0, RoundingMode.HALF_UP);
    }

    public boolean isVerrouille() {
        return CommandeAchatSaisieService.estVerrouillee(commande);
    }

    public List<Article> completerArticle(String q) { return articleService.suggestions(q); }
    public List<Fournisseur> completerFournisseur(String q) { return fournisseurService.suggestions(q); }
    public List<Devise> completerDevise(String q) { return deviseService.suggestions(q); }
    public List<DossierImport> completerDossierImport(String q) { return dossierImportService.suggestions(q); }
    public List<String> getValeursStatut() { return CommandeAchat.VALEURS_STATUT; }

    public boolean isEnEdition() { return enEdition; }
    public CommandeAchat getCommande() { return commande; }
    public List<LigneCommandeAchat> getLignes() { return lignes; }
}
