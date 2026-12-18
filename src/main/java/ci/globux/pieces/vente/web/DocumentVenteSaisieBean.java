package ci.globux.pieces.vente.web;

import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.caisse.service.ModePaiementService;
import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Taxe;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.MagasinService;
import ci.globux.pieces.referentiel.service.TaxeService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.entite.VehiculeClient;
import ci.globux.pieces.tiers.service.ClientService;
import ci.globux.pieces.tiers.service.VehiculeClientService;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.entite.AffectationReglement;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteSaisieService;
import ci.globux.pieces.vente.service.DocumentVenteService;
import jakarta.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.primefaces.PrimeFaces;
import org.springframework.stereotype.Component;

/**
 * Page /vente/document_vente.xhtml : liste des documents de vente, puis saisie
 * de l'en-tête ET des lignes sur la même page (devis, commande, BL, facture, avoir, ticket).
 */
@Component("documentVenteSaisieBean")
@ViewScoped
public class DocumentVenteSaisieBean extends CrudBean<DocumentVente, Long> {

    private final transient DocumentVenteService documentVenteService;
    private final transient DocumentVenteSaisieService saisie;
    private final transient ArticleService articleService;
    private final transient ClientService clientService;
    private final transient VehiculeClientService vehiculeClientService;
    private final transient MagasinService magasinService;
    private final transient DepotService depotService;
    private final transient UtilisateurService utilisateurService;
    private final transient TaxeService taxeService;
    private final transient ModePaiementService modePaiementService;

    private boolean enEdition;
    private String typeNouveau = "FACTURE";
    private DocumentVente document;
    private List<LigneDocumentVente> lignes = new ArrayList<>();
    private List<LigneDocumentVente> supprimees = new ArrayList<>();
    private List<Taxe> taxes;
    private List<ModePaiement> modesPaiement;

    // encaissement
    private ModePaiement modePaiement;
    private BigDecimal montantEncaisse;
    private BigDecimal montantRecu;
    private String referenceTransaction;
    private BigDecimal dernierRecu;
    private BigDecimal dernierRendu;

    public DocumentVenteSaisieBean(DocumentVenteService documentVenteService, DocumentVenteSaisieService saisie,
                                   ArticleService articleService, ClientService clientService,
                                   VehiculeClientService vehiculeClientService, MagasinService magasinService,
                                   DepotService depotService, UtilisateurService utilisateurService,
                                   TaxeService taxeService, ModePaiementService modePaiementService) {
        super(documentVenteService);
        this.documentVenteService = documentVenteService;
        this.saisie = saisie;
        this.articleService = articleService;
        this.clientService = clientService;
        this.vehiculeClientService = vehiculeClientService;
        this.magasinService = magasinService;
        this.depotService = depotService;
        this.utilisateurService = utilisateurService;
        this.taxeService = taxeService;
        this.modePaiementService = modePaiementService;
    }

    @Override
    protected DocumentVente creer() {
        return new DocumentVente();
    }

    // ------------------------------------------------------------------ navigation liste / document

    public void nouveauDocument() {
        document = saisie.nouveau(typeNouveau);
        lignes = new ArrayList<>();
        supprimees = new ArrayList<>();
        lignes.add(saisie.nouvelleLigne(document));
        enEdition = true;
    }

    public void ouvrir(DocumentVente d) {
        document = documentVenteService.trouver(d.getId()).orElse(d);
        lignes = saisie.lignesDe(document);
        supprimees = new ArrayList<>();
        enEdition = true;
    }

    public void fermer() {
        enEdition = false;
        document = null;
        dernierRecu = null;
        dernierRendu = null;
    }

    // ------------------------------------------------------------------ lignes

    public void ajouterLigne() {
        lignes.add(saisie.nouvelleLigne(document));
    }

    public void retirerLigne(LigneDocumentVente l) {
        lignes.remove(l);
        supprimees.add(l);
    }

    public void articleChoisi(LigneDocumentVente l) {
        saisie.appliquerArticle(document, l);
    }

    public BigDecimal montant(LigneDocumentVente l) {
        return DocumentVenteSaisieService.montantHt(l);
    }

    // ------------------------------------------------------------------ actions

    public void enregistrerDocument() {
        try {
            document = saisie.enregistrer(document, lignes, supprimees);
            lignes = saisie.lignesDe(document);
            supprimees = new ArrayList<>();
            Messages.info("Document " + document.getNumero() + " enregistré.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void validerDocument() {
        try {
            document = saisie.enregistrer(document, lignes, supprimees);
            supprimees = new ArrayList<>();
            document = saisie.valider(document.getId());
            lignes = saisie.lignesDe(document);
            Messages.info("Document " + document.getNumero() + " validé.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
            if (document.getId() != null) {
                documentVenteService.trouver(document.getId()).ifPresent(d -> document = d);
                lignes = saisie.lignesDe(document);
            }
        }
    }

    // ------------------------------------------------------------------ encaissement

    public void preparerEncaissement() {
        modePaiement = getModesPaiement().stream().filter(m -> "ESPECES".equals(m.getCode())).findFirst()
                .orElse(getModesPaiement().isEmpty() ? null : getModesPaiement().get(0));
        montantEncaisse = getResteDu();
        montantRecu = null;
        referenceTransaction = null;
    }

    public void encaisser() {
        try {
            saisie.encaisser(document.getId(), modePaiement, montantEncaisse, referenceTransaction);
            if (modePaiement != null && "ESPECES".equals(modePaiement.getCode()) && montantRecu != null
                    && montantRecu.compareTo(montantEncaisse) >= 0) {
                dernierRecu = montantRecu;
                dernierRendu = montantRecu.subtract(montantEncaisse);
            } else {
                dernierRecu = null;
                dernierRendu = null;
            }
            documentVenteService.trouver(document.getId()).ifPresent(d -> document = d);
            Messages.info("Encaissement enregistré." + (dernierRendu != null && dernierRendu.signum() > 0
                    ? " Monnaie à rendre : " + dernierRendu.setScale(0, RoundingMode.HALF_UP).toPlainString() + " FCFA." : ""));
            PrimeFaces.current().ajax().addCallbackParam("succes", true);
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    /** Monnaie à rendre affichée en direct dans la fenêtre d'encaissement (espèces). */
    public BigDecimal getMonnaieARendre() {
        if (montantRecu == null || montantEncaisse == null) {
            return BigDecimal.ZERO;
        }
        return montantRecu.subtract(montantEncaisse).max(BigDecimal.ZERO);
    }

    public boolean isEncaissable() {
        return DocumentVenteSaisieService.estEncaissable(document);
    }

    public List<AffectationReglement> getReglements() {
        return saisie.reglementsDe(document);
    }

    public List<ModePaiement> getModesPaiement() {
        if (modesPaiement == null) {
            modesPaiement = modePaiementService.tous().stream().filter(m -> Boolean.TRUE.equals(m.getActif())).toList();
        }
        return modesPaiement;
    }

    /** Paramètres ajoutés au lien du ticket (espèces reçues et monnaie rendue du dernier encaissement). */
    public String getParametresTicket() {
        if (dernierRecu == null) {
            return "";
        }
        return "&recu=" + dernierRecu.setScale(0, RoundingMode.HALF_UP).toPlainString()
                + "&rendu=" + dernierRendu.setScale(0, RoundingMode.HALF_UP).toPlainString();
    }

    public ModePaiement getModePaiement() { return modePaiement; }
    public void setModePaiement(ModePaiement modePaiement) { this.modePaiement = modePaiement; }
    public BigDecimal getMontantEncaisse() { return montantEncaisse; }
    public void setMontantEncaisse(BigDecimal montantEncaisse) { this.montantEncaisse = montantEncaisse; }
    public BigDecimal getMontantRecu() { return montantRecu; }
    public void setMontantRecu(BigDecimal montantRecu) { this.montantRecu = montantRecu; }
    public String getReferenceTransaction() { return referenceTransaction; }
    public void setReferenceTransaction(String referenceTransaction) { this.referenceTransaction = referenceTransaction; }

    // ------------------------------------------------------------------ totaux affichés en direct

    private DocumentVente totaux() {
        DocumentVente t = new DocumentVente();
        DocumentVenteSaisieService.calculerTotaux(t, lignes);
        return t;
    }

    public BigDecimal getTotalHt() { return totaux().getTotalHt(); }
    public BigDecimal getTotalRemise() { return totaux().getTotalRemise(); }
    public BigDecimal getTotalTva() { return totaux().getTotalTva(); }
    public BigDecimal getTotalTtc() { return totaux().getTotalTtc(); }

    public BigDecimal getResteDu() {
        BigDecimal regle = document == null || document.getMontantRegle() == null ? BigDecimal.ZERO : document.getMontantRegle();
        return getTotalTtc().subtract(regle);
    }

    public boolean isVerrouille() {
        return DocumentVenteSaisieService.estVerrouille(document);
    }

    // ------------------------------------------------------------------ listes de choix

    public List<Article> completerArticle(String q) { return articleService.suggestions(q); }
    public List<Client> completerClient(String q) { return clientService.suggestions(q); }
    public List<VehiculeClient> completerVehiculeClient(String q) { return vehiculeClientService.suggestions(q); }
    public List<Magasin> completerMagasin(String q) { return magasinService.suggestions(q); }
    public List<Depot> completerDepot(String q) { return depotService.suggestions(q); }
    public List<Utilisateur> completerUtilisateur(String q) { return utilisateurService.suggestions(q); }
    public List<DocumentVente> completerDocumentVente(String q) { return documentVenteService.suggestions(q); }

    public List<Taxe> getTaxes() {
        if (taxes == null) {
            taxes = taxeService.tous();
        }
        return taxes;
    }

    public List<String> getValeursType() { return DocumentVente.VALEURS_TYPE; }

    // ------------------------------------------------------------------ accesseurs

    public boolean isEnEdition() { return enEdition; }
    public String getTypeNouveau() { return typeNouveau; }
    public void setTypeNouveau(String typeNouveau) { this.typeNouveau = typeNouveau; }
    public DocumentVente getDocument() { return document; }
    public List<LigneDocumentVente> getLignes() { return lignes; }
}
