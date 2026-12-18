package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.EmplacementService;
import ci.globux.pieces.stock.entite.Inventaire;
import ci.globux.pieces.stock.entite.LigneInventaire;
import ci.globux.pieces.stock.service.InventaireSaisieService;
import ci.globux.pieces.stock.service.InventaireService;
import jakarta.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Page /stock/inventaire.xhtml : liste des inventaires, puis en-tête + lignes sur le même écran,
 * comptage, validation (ajustement du stock) et annulation.
 */
@Component("inventaireBean")
@ViewScoped
public class InventaireBean extends CrudBean<Inventaire, Long> {

    private final transient InventaireService inventaireService;
    private final transient InventaireSaisieService saisie;
    private final transient DepotService depotService;
    private final transient ArticleService articleService;
    private final transient EmplacementService emplacementService;

    private boolean enEdition;
    private Inventaire inventaire;
    private List<LigneInventaire> lignes = new ArrayList<>();
    private List<LigneInventaire> supprimees = new ArrayList<>();

    public InventaireBean(InventaireService inventaireService, InventaireSaisieService saisie, DepotService depotService,
                          ArticleService articleService, EmplacementService emplacementService) {
        super(inventaireService);
        this.inventaireService = inventaireService;
        this.saisie = saisie;
        this.depotService = depotService;
        this.articleService = articleService;
        this.emplacementService = emplacementService;
    }

    @Override
    protected Inventaire creer() { return new Inventaire(); }

    // ------------------------------------------------------------------ navigation

    public void nouvelInventaire() {
        inventaire = saisie.nouvelInventaire();
        lignes = new ArrayList<>();
        supprimees = new ArrayList<>();
        enEdition = true;
    }

    public void ouvrir(Inventaire i) {
        inventaire = inventaireService.trouver(i.getId()).orElse(i);
        lignes = saisie.lignesDe(inventaire);
        supprimees = new ArrayList<>();
        enEdition = true;
    }

    public void fermer() {
        enEdition = false;
        inventaire = null;
    }

    // ------------------------------------------------------------------ lignes

    public void ajouterLigne() { lignes.add(saisie.nouvelleLigne()); }

    public void retirerLigne(LigneInventaire l) {
        lignes.remove(l);
        supprimees.add(l);
    }

    /** Article ou emplacement choisi : la quantité théorique reprend le stock actuel. */
    public void actualiserTheorique(LigneInventaire l) {
        l.setQuantiteTheorique(saisie.quantiteTheorique(inventaire, l));
    }

    public void chargerStock() {
        try {
            List<LigneInventaire> ajout = saisie.lignesDuStock(inventaire, lignes);
            lignes.removeIf(l -> l.getId() == null && l.getArticle() == null);
            lignes.addAll(ajout);
            Messages.info(ajout.isEmpty() ? "Aucun nouvel article en stock dans ce dépôt."
                    : ajout.size() + " ligne(s) ajoutée(s) depuis le stock du dépôt.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public BigDecimal ecart(LigneInventaire l) {
        if (l.getQuantiteComptee() == null || l.getQuantiteTheorique() == null) {
            return null;
        }
        return l.getQuantiteComptee().subtract(l.getQuantiteTheorique());
    }

    // ------------------------------------------------------------------ actions

    private void recharger() {
        inventaireService.trouver(inventaire.getId()).ifPresent(i -> inventaire = i);
        lignes = saisie.lignesDe(inventaire);
        supprimees = new ArrayList<>();
    }

    /**
     * Après une erreur, la transaction est annulée mais les objets de l'écran ont pu recevoir un id / une version
     * qui n'existent pas en base : on les remet à zéro pour que la saisie reste enregistrable.
     */
    private void apresErreur() {
        if (inventaire.getId() != null && inventaireService.trouver(inventaire.getId()).isPresent()) {
            List<LigneInventaire> enBase = saisie.lignesDe(inventaire);
            for (LigneInventaire l : lignes) {
                if (l.getId() != null && enBase.stream().noneMatch(b -> b.getId().equals(l.getId()))) {
                    l.setId(null);
                    l.setVersion(null);
                }
            }
            return;
        }
        inventaire.setId(null);
        inventaire.setVersion(null);
        inventaire.setNumero(null);
        for (LigneInventaire l : lignes) {
            l.setId(null);
            l.setVersion(null);
        }
    }

    public void enregistrerInventaire() {
        try {
            inventaire = saisie.enregistrer(inventaire, lignes, supprimees);
            recharger();
            Messages.info("Inventaire " + inventaire.getNumero() + " enregistré.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
            apresErreur();
        }
    }

    public void validerInventaire() {
        try {
            inventaire = saisie.enregistrer(inventaire, lignes, supprimees);
            recharger();                      // versions à jour avant la validation
            inventaire = saisie.valider(inventaire.getId());
            recharger();
            Messages.info("Inventaire " + inventaire.getNumero() + " validé : le stock du dépôt a été ajusté.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
            apresErreur();
        }
    }

    public void annulerInventaire() {
        try {
            inventaire = saisie.annuler(inventaire.getId());
            Messages.info("Inventaire annulé.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    // ------------------------------------------------------------------ états / listes

    public boolean isModifiableLignes() { return inventaire != null && "EN_COURS".equals(inventaire.getStatut()); }

    public List<Depot> completerDepot(String q) { return depotService.suggestions(q); }
    public List<Article> completerArticle(String q) { return articleService.suggestions(q); }
    public List<Emplacement> completerEmplacement(String q) { return emplacementService.suggestions(q); }

    public List<String> getValeursType() { return Inventaire.VALEURS_TYPE; }
    public List<String> getValeursStatut() { return Inventaire.VALEURS_STATUT; }

    public boolean isEnEdition() { return enEdition; }
    public Inventaire getInventaire() { return inventaire; }
    public List<LigneInventaire> getLignes() { return lignes; }
}
