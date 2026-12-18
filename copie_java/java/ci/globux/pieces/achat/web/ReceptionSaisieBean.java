package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.LigneReception;
import ci.globux.pieces.achat.entite.Reception;
import ci.globux.pieces.achat.service.ReceptionSaisieService;
import ci.globux.pieces.achat.service.ReceptionService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.EmplacementService;
import jakarta.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Page /achat/reception.xhtml : liste des réceptions, puis en-tête + lignes sur la même page. */
@Component("receptionSaisieBean")
@ViewScoped
public class ReceptionSaisieBean extends CrudBean<Reception, Long> {

    private final transient ReceptionService receptionService;
    private final transient ReceptionSaisieService saisie;
    private final transient DepotService depotService;
    private final transient EmplacementService emplacementService;

    private boolean enEdition;
    private Reception reception;
    private List<LigneReception> lignes = new ArrayList<>();
    private List<LigneReception> supprimees = new ArrayList<>();

    public ReceptionSaisieBean(ReceptionService receptionService, ReceptionSaisieService saisie,
                               DepotService depotService, EmplacementService emplacementService) {
        super(receptionService);
        this.receptionService = receptionService;
        this.saisie = saisie;
        this.depotService = depotService;
        this.emplacementService = emplacementService;
    }

    @Override
    protected Reception creer() {
        return new Reception();
    }

    public void nouvelleReception() {
        reception = saisie.nouvelle();
        lignes = new ArrayList<>();
        supprimees = new ArrayList<>();
        enEdition = true;
    }

    public void ouvrir(Reception r) {
        reception = receptionService.trouver(r.getId()).orElse(r);
        lignes = saisie.lignesDe(reception);
        supprimees = new ArrayList<>();
        enEdition = true;
    }

    public void fermer() {
        enEdition = false;
        reception = null;
    }

    /** Après le choix de la commande : chargement des lignes restant à recevoir. */
    public void commandeChoisie() {
        supprimees.addAll(lignes);
        lignes = saisie.lignesDepuisCommande(reception);
        if (lignes.isEmpty()) {
            Messages.erreur("Cette commande ne contient plus rien à recevoir.");
        }
    }

    public void retirerLigne(LigneReception l) {
        lignes.remove(l);
        supprimees.add(l);
    }

    public void repartirFrais() {
        try {
            saisie.repartirFrais(reception, lignes);
            Messages.info("Frais d'approche répartis selon la clé du dossier d'importation.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void enregistrerReception() {
        try {
            reception = saisie.enregistrer(reception, lignes, supprimees);
            lignes = saisie.lignesDe(reception);
            supprimees = new ArrayList<>();
            Messages.info("Réception " + reception.getNumero() + " enregistrée.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void validerReception() {
        try {
            reception = saisie.enregistrer(reception, lignes, supprimees);
            supprimees = new ArrayList<>();
            reception = saisie.valider(reception.getId());
            lignes = saisie.lignesDe(reception);
            Messages.info("Réception " + reception.getNumero() + " validée : stock et CUMP mis à jour.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
            if (reception.getId() != null) {
                receptionService.trouver(reception.getId()).ifPresent(r -> reception = r);
                lignes = saisie.lignesDe(reception);
            }
        }
    }

    public BigDecimal restant(LigneReception l) {
        return l.getLigneCommande() == null ? BigDecimal.ZERO : ReceptionSaisieService.restant(l.getLigneCommande());
    }

    /** Coût de revient affiché en direct (le coût enregistré est calculé par la base). */
    public BigDecimal coutRevient(LigneReception l) {
        BigDecimal p = l.getPrixAchatXof() == null ? BigDecimal.ZERO : l.getPrixAchatXof();
        BigDecimal f = l.getFraisApprocheUnitaire() == null ? BigDecimal.ZERO : l.getFraisApprocheUnitaire();
        return p.add(f);
    }

    public BigDecimal montant(LigneReception l) {
        BigDecimal q = l.getQuantite() == null ? BigDecimal.ZERO : l.getQuantite();
        return coutRevient(l).multiply(q).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return lignes.stream().map(this::montant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isVerrouille() {
        return ReceptionSaisieService.estVerrouillee(reception);
    }

    public boolean isAvecDossier() {
        return reception != null && reception.getCommandeAchat() != null && reception.getCommandeAchat().getDossierImport() != null;
    }

    public List<CommandeAchat> completerCommandeAchat(String q) { return saisie.commandesAReceptionner(q); }
    public List<Depot> completerDepot(String q) { return depotService.suggestions(q); }
    public List<Emplacement> completerEmplacement(String q) { return emplacementService.suggestions(q); }

    public boolean isEnEdition() { return enEdition; }
    public Reception getReception() { return reception; }
    public List<LigneReception> getLignes() { return lignes; }
}
