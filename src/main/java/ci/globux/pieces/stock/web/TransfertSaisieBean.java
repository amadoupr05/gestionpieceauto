package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.stock.entite.LigneTransfert;
import ci.globux.pieces.stock.entite.Transfert;
import ci.globux.pieces.stock.service.TransfertSaisieService;
import ci.globux.pieces.stock.service.TransfertService;
import jakarta.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Page /stock/transfert.xhtml : liste des transferts, puis en-tête + lignes, expédition et réception. */
@Component("transfertSaisieBean")
@ViewScoped
public class TransfertSaisieBean extends CrudBean<Transfert, Long> {

    private final transient TransfertService transfertService;
    private final transient TransfertSaisieService saisie;
    private final transient ArticleService articleService;
    private final transient DepotService depotService;

    private boolean enEdition;
    private Transfert transfert;
    private List<LigneTransfert> lignes = new ArrayList<>();
    private List<LigneTransfert> supprimees = new ArrayList<>();

    public TransfertSaisieBean(TransfertService transfertService, TransfertSaisieService saisie,
                               ArticleService articleService, DepotService depotService) {
        super(transfertService);
        this.transfertService = transfertService;
        this.saisie = saisie;
        this.articleService = articleService;
        this.depotService = depotService;
    }

    @Override
    protected Transfert creer() {
        return new Transfert();
    }

    public void nouveauTransfert() {
        transfert = new Transfert();
        lignes = new ArrayList<>();
        supprimees = new ArrayList<>();
        lignes.add(saisie.nouvelleLigne());
        enEdition = true;
    }

    public void ouvrir(Transfert t) {
        transfert = transfertService.trouver(t.getId()).orElse(t);
        lignes = saisie.lignesDe(transfert);
        supprimees = new ArrayList<>();
        if ("EXPEDIE".equals(transfert.getStatut())) {
            lignes.forEach(l -> {
                if (l.getQuantiteRecue() == null) {
                    l.setQuantiteRecue(l.getQuantiteEnvoyee());
                }
            });
        }
        enEdition = true;
    }

    public void fermer() {
        enEdition = false;
        transfert = null;
    }

    public void ajouterLigne() { lignes.add(saisie.nouvelleLigne()); }

    public void retirerLigne(LigneTransfert l) {
        lignes.remove(l);
        supprimees.add(l);
    }

    private void recharger() {
        transfertService.trouver(transfert.getId()).ifPresent(t -> transfert = t);
        lignes = saisie.lignesDe(transfert);
    }

    public void enregistrerTransfert() {
        try {
            transfert = saisie.enregistrer(transfert, lignes, supprimees);
            supprimees = new ArrayList<>();
            lignes = saisie.lignesDe(transfert);
            Messages.info("Transfert " + transfert.getNumero() + " enregistré.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void expedier() {
        try {
            transfert = saisie.enregistrer(transfert, lignes, supprimees);
            supprimees = new ArrayList<>();
            transfert = saisie.expedier(transfert.getId());
            ouvrir(transfert);
            Messages.info("Transfert " + transfert.getNumero() + " expédié : stock du dépôt de départ diminué.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
            if (transfert.getId() != null) {
                recharger();
            }
        }
    }

    public void receptionner() {
        try {
            transfert = saisie.receptionner(transfert.getId(), lignes);
            lignes = saisie.lignesDe(transfert);
            Messages.info("Transfert " + transfert.getNumero() + " réceptionné : stock du dépôt d'arrivée augmenté.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void annulerTransfert() {
        try {
            transfert = saisie.annuler(transfert.getId());
            Messages.info("Transfert annulé.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public BigDecimal disponible(LigneTransfert l) { return saisie.disponible(transfert, l); }

    public BigDecimal ecart(LigneTransfert l) {
        if (l.getQuantiteRecue() == null || l.getQuantiteEnvoyee() == null) {
            return BigDecimal.ZERO;
        }
        return l.getQuantiteRecue().subtract(l.getQuantiteEnvoyee());
    }

    public boolean isModifiableLignes() { return transfert != null && "BROUILLON".equals(transfert.getStatut()); }
    public boolean isAReceptionner() { return transfert != null && "EXPEDIE".equals(transfert.getStatut()); }
    public boolean isRecuOuEnvoye() { return transfert != null && ("EXPEDIE".equals(transfert.getStatut()) || "RECU".equals(transfert.getStatut())); }

    public List<Article> completerArticle(String q) { return articleService.suggestions(q); }
    public List<Depot> completerDepot(String q) { return depotService.suggestions(q); }

    public boolean isEnEdition() { return enEdition; }
    public Transfert getTransfert() { return transfert; }
    public List<LigneTransfert> getLignes() { return lignes; }
}
