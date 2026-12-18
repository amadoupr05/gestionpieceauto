package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.JournalService;
import ci.globux.pieces.commun.Numerotation;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.securite.UtilisateurCourant;
import ci.globux.pieces.stock.depot.InventaireRepository;
import ci.globux.pieces.stock.depot.LigneInventaireRepository;
import ci.globux.pieces.stock.depot.MouvementStockRepository;
import ci.globux.pieces.stock.depot.StockRepository;
import ci.globux.pieces.stock.entite.Inventaire;
import ci.globux.pieces.stock.entite.LigneInventaire;
import ci.globux.pieces.stock.entite.MouvementStock;
import ci.globux.pieces.stock.entite.Stock;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inventaire (en-tête + lignes) sur un seul écran : EN_COURS → VALIDE (ajustement du stock) ou ANNULE.
 * À la validation, chaque écart génère un mouvement de stock « INVENTAIRE » ; le trigger PostgreSQL
 * met alors à jour la table stock.
 */
@Service
@Transactional(readOnly = true)
public class InventaireSaisieService {

    private final InventaireRepository inventaires;
    private final LigneInventaireRepository lignes;
    private final StockRepository stocks;
    private final MouvementStockRepository mouvements;
    private final UtilisateurCourant courant;
    private final Numerotation numerotation;
    private final JournalService journal;

    public InventaireSaisieService(InventaireRepository inventaires, LigneInventaireRepository lignes, StockRepository stocks,
                                   MouvementStockRepository mouvements, UtilisateurCourant courant,
                                   Numerotation numerotation, JournalService journal) {
        this.inventaires = inventaires;
        this.lignes = lignes;
        this.stocks = stocks;
        this.mouvements = mouvements;
        this.courant = courant;
        this.numerotation = numerotation;
        this.journal = journal;
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private static String cle(LigneInventaire l) {
        return l.getArticle().getId() + "/" + (l.getEmplacement() == null ? "-" : l.getEmplacement().getId());
    }

    public Inventaire nouvelInventaire() {
        Inventaire inv = new Inventaire();
        inv.setType("COMPLET");
        return inv;
    }

    public List<LigneInventaire> lignesDe(Inventaire inv) {
        return inv == null || inv.getId() == null
                ? new ArrayList<>() : new ArrayList<>(lignes.findByInventaire_IdOrderByIdAsc(inv.getId()));
    }

    public LigneInventaire nouvelleLigne() {
        LigneInventaire l = new LigneInventaire();
        l.setQuantiteTheorique(BigDecimal.ZERO);
        return l;
    }

    /** Quantité actuellement en stock pour l'article / dépôt / emplacement de la ligne. */
    public BigDecimal quantiteTheorique(Inventaire inv, LigneInventaire l) {
        if (inv == null || inv.getDepot() == null || l.getArticle() == null) {
            return BigDecimal.ZERO;
        }
        Long article = l.getArticle().getId();
        Long depot = inv.getDepot().getId();
        return nz(l.getEmplacement() == null
                ? stocks.quantiteSansEmplacement(article, depot)
                : stocks.quantiteALEmplacement(article, depot, l.getEmplacement().getId()));
    }

    /** Ajoute une ligne par article présent en stock dans le dépôt (sans doublonner les lignes déjà saisies). */
    public List<LigneInventaire> lignesDuStock(Inventaire inv, List<LigneInventaire> existantes) {
        if (inv == null || inv.getDepot() == null) {
            throw new RegleMetierException("Choisissez d'abord le dépôt à inventorier.");
        }
        Set<String> deja = new HashSet<>();
        for (LigneInventaire l : existantes) {
            if (l.getArticle() != null) {
                deja.add(cle(l));
            }
        }
        List<LigneInventaire> ajout = new ArrayList<>();
        for (Stock s : stocks.findByDepot_IdOrderByArticle_DesignationAsc(inv.getDepot().getId())) {
            LigneInventaire l = new LigneInventaire();
            l.setArticle(s.getArticle());
            l.setEmplacement(s.getEmplacement());
            l.setQuantiteTheorique(nz(s.getQuantite()));
            if (deja.add(cle(l))) {
                ajout.add(l);
            }
        }
        return ajout;
    }

    private void controler(Inventaire inv, List<LigneInventaire> ls, boolean pourValidation) {
        if (inv.getDepot() == null) {
            throw new RegleMetierException("Le dépôt est obligatoire.");
        }
        if (inv.getType() == null) {
            throw new RegleMetierException("Le type d'inventaire est obligatoire.");
        }
        Set<String> cles = new HashSet<>();
        int i = 0;
        for (LigneInventaire l : ls) {
            i++;
            if (l.getArticle() == null) {
                throw new RegleMetierException("Ligne " + i + " : choisissez un article.");
            }
            if (l.getEmplacement() != null && l.getEmplacement().getDepot() != null
                    && !l.getEmplacement().getDepot().getId().equals(inv.getDepot().getId())) {
                throw new RegleMetierException("Ligne " + i + " : l'emplacement n'appartient pas au dépôt inventorié.");
            }
            if (!cles.add(cle(l))) {
                throw new RegleMetierException("Ligne " + i + " : « " + l.getArticle().getDesignation()
                        + " » figure déjà sur une autre ligne pour le même emplacement.");
            }
            if (l.getQuantiteComptee() != null && l.getQuantiteComptee().signum() < 0) {
                throw new RegleMetierException("Ligne " + i + " : la quantité comptée ne peut pas être négative.");
            }
            if (pourValidation && l.getQuantiteComptee() == null) {
                throw new RegleMetierException("Ligne " + i + " : saisissez la quantité comptée avant de valider.");
            }
        }
        if (pourValidation && ls.isEmpty()) {
            throw new RegleMetierException("Ajoutez au moins une ligne avant de valider.");
        }
    }

    private Inventaire verifierEnCours(Long id) {
        Inventaire enBase = inventaires.findById(id).orElseThrow(() -> new RegleMetierException("Inventaire introuvable."));
        if (!"EN_COURS".equals(enBase.getStatut())) {
            throw new RegleMetierException("L'inventaire " + enBase.getNumero() + " est " + enBase.getStatut()
                    + " : il n'est plus modifiable.");
        }
        return enBase;
    }

    @Transactional
    public Inventaire enregistrer(Inventaire inv, List<LigneInventaire> ls, List<LigneInventaire> supprimees) {
        if (inv.getId() != null) {
            verifierEnCours(inv.getId());
        }
        controler(inv, ls, false);
        boolean nouveau = inv.getId() == null;
        if (inv.getNumero() == null || inv.getNumero().isBlank()) {
            inv.setNumero(numerotation.prochain("inventaire", "INV"));
        }
        Inventaire res = inventaires.saveAndFlush(inv);
        for (LigneInventaire s : supprimees) {
            if (s.getId() != null) {
                lignes.deleteById(s.getId());
            }
        }
        lignes.flush();
        Utilisateur u = courant.utilisateur().orElse(null);
        for (LigneInventaire l : ls) {
            l.setInventaire(res);
            if (l.getQuantiteTheorique() == null) {
                l.setQuantiteTheorique(quantiteTheorique(res, l));
            }
            if (l.getQuantiteComptee() != null && l.getComptePar() == null) {
                l.setComptePar(u);
            }
        }
        lignes.saveAllAndFlush(ls);
        journal.journaliser(nouveau ? "CREATION" : "MODIFICATION", "Inventaire", res.getId());
        return res;
    }

    /**
     * Validation : la quantité théorique est recalculée sur le stock actuel (les ventes ou réceptions faites
     * pendant le comptage sont ainsi prises en compte), puis chaque écart génère un mouvement INVENTAIRE.
     */
    @Transactional
    public Inventaire valider(Long inventaireId) {
        Inventaire inv = verifierEnCours(inventaireId);
        List<LigneInventaire> ls = lignes.findByInventaire_IdOrderByIdAsc(inventaireId);
        controler(inv, ls, true);
        Utilisateur u = courant.utilisateur().orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
        for (LigneInventaire l : ls) {
            BigDecimal theorique = quantiteTheorique(inv, l);
            l.setQuantiteTheorique(theorique);
            if (l.getComptePar() == null) {
                l.setComptePar(u);
            }
            BigDecimal ecart = l.getQuantiteComptee().subtract(theorique);
            if (ecart.signum() != 0) {
                MouvementStock m = new MouvementStock();
                m.setType("INVENTAIRE");
                m.setArticle(l.getArticle());
                m.setDepot(inv.getDepot());
                m.setEmplacement(l.getEmplacement());
                m.setQuantite(ecart);
                m.setCoutUnitaire(nz(l.getArticle().getCump()));
                m.setDocumentType("INVENTAIRE");
                m.setDocumentId(inv.getId());
                m.setUtilisateur(u);
                m.setMotif("Écart d'inventaire " + inv.getNumero());
                mouvements.save(m);       // le trigger PostgreSQL met à jour la table stock
            }
        }
        lignes.saveAllAndFlush(ls);
        mouvements.flush();
        inv.setStatut("VALIDE");
        inv.setDateValidation(LocalDateTime.now());
        inv.setValidePar(u);
        Inventaire res = inventaires.saveAndFlush(inv);
        journal.journaliser("VALIDATION", "Inventaire", res.getId());
        return res;
    }

    @Transactional
    public Inventaire annuler(Long inventaireId) {
        Inventaire inv = verifierEnCours(inventaireId);
        inv.setStatut("ANNULE");
        Inventaire res = inventaires.saveAndFlush(inv);
        journal.journaliser("ANNULATION", "Inventaire", res.getId());
        return res;
    }
}
