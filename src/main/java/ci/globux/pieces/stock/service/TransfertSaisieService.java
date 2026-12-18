package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.JournalService;
import ci.globux.pieces.commun.Numerotation;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.securite.UtilisateurCourant;
import ci.globux.pieces.stock.depot.LigneTransfertRepository;
import ci.globux.pieces.stock.depot.MouvementStockRepository;
import ci.globux.pieces.stock.depot.StockRepository;
import ci.globux.pieces.stock.depot.TransfertRepository;
import ci.globux.pieces.stock.entite.LigneTransfert;
import ci.globux.pieces.stock.entite.MouvementStock;
import ci.globux.pieces.stock.entite.Transfert;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Transfert entre dépôts (en-tête + lignes) : BROUILLON → EXPEDIE (sortie du dépôt source) → RECU (entrée au dépôt
 * destination, avec les quantités réellement reçues).
 */
@Service
@Transactional(readOnly = true)
public class TransfertSaisieService {

    private final TransfertRepository transferts;
    private final LigneTransfertRepository lignes;
    private final StockRepository stocks;
    private final MouvementStockRepository mouvements;
    private final UtilisateurCourant courant;
    private final Numerotation numerotation;
    private final JournalService journal;

    public TransfertSaisieService(TransfertRepository transferts, LigneTransfertRepository lignes, StockRepository stocks,
                                  MouvementStockRepository mouvements, UtilisateurCourant courant,
                                  Numerotation numerotation, JournalService journal) {
        this.transferts = transferts;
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

    public List<LigneTransfert> lignesDe(Transfert t) {
        return t == null || t.getId() == null ? new ArrayList<>() : new ArrayList<>(lignes.findByTransfert_IdOrderByIdAsc(t.getId()));
    }

    public LigneTransfert nouvelleLigne() {
        LigneTransfert l = new LigneTransfert();
        l.setQuantiteEnvoyee(BigDecimal.ONE);
        return l;
    }

    public BigDecimal disponible(Transfert t, LigneTransfert l) {
        if (t == null || t.getDepotSource() == null || l.getArticle() == null) {
            return null;
        }
        return nz(stocks.quantiteEnStock(l.getArticle().getId(), t.getDepotSource().getId()));
    }

    @Transactional
    public Transfert enregistrer(Transfert t, List<LigneTransfert> ls, List<LigneTransfert> supprimees) {
        if (t.getId() != null) {
            Transfert enBase = transferts.findById(t.getId()).orElseThrow(() -> new RegleMetierException("Transfert introuvable."));
            if (!"BROUILLON".equals(enBase.getStatut())) {
                throw new RegleMetierException("Le transfert " + enBase.getNumero() + " est déjà expédié : il n'est plus modifiable.");
            }
        }
        if (t.getDepotSource() == null || t.getDepotDestination() == null) {
            throw new RegleMetierException("Choisissez le dépôt de départ et le dépôt d'arrivée.");
        }
        if (t.getDepotSource().getId().equals(t.getDepotDestination().getId())) {
            throw new RegleMetierException("Le dépôt d'arrivée doit être différent du dépôt de départ.");
        }
        int i = 0;
        for (LigneTransfert l : ls) {
            i++;
            if (l.getArticle() == null) {
                throw new RegleMetierException("Ligne " + i + " : choisissez un article.");
            }
            if (l.getQuantiteEnvoyee() == null || l.getQuantiteEnvoyee().signum() <= 0) {
                throw new RegleMetierException("Ligne " + i + " : la quantité doit être supérieure à 0.");
            }
        }
        boolean nouveau = t.getId() == null;
        if (t.getNumero() == null || t.getNumero().isBlank()) {
            t.setNumero(numerotation.prochain("transfert", "TR"));
        }
        Transfert res = transferts.saveAndFlush(t);
        for (LigneTransfert s : supprimees) {
            if (s.getId() != null) {
                lignes.deleteById(s.getId());
            }
        }
        for (LigneTransfert l : ls) {
            l.setTransfert(res);
        }
        lignes.saveAllAndFlush(ls);
        journal.journaliser(nouveau ? "CREATION" : "MODIFICATION", "Transfert", res.getId());
        return res;
    }

    private MouvementStock mouvement(Transfert t, LigneTransfert l, BigDecimal quantite, Utilisateur u, boolean sortie) {
        MouvementStock m = new MouvementStock();
        m.setType("TRANSFERT");
        m.setArticle(l.getArticle());
        m.setDepot(sortie ? t.getDepotSource() : t.getDepotDestination());
        m.setQuantite(sortie ? quantite.negate() : quantite);
        m.setCoutUnitaire(nz(l.getArticle().getCump()));
        m.setDocumentType("TRANSFERT");
        m.setDocumentId(t.getId());
        m.setUtilisateur(u);
        m.setMotif((sortie ? "Envoi vers " + t.getDepotDestination().getNom() : "Réception depuis " + t.getDepotSource().getNom())
                + " – " + t.getNumero());
        return m;
    }

    /** Expédition : contrôle du stock disponible au départ, puis sortie de stock. */
    @Transactional
    public Transfert expedier(Long transfertId) {
        Transfert t = transferts.findById(transfertId).orElseThrow(() -> new RegleMetierException("Transfert introuvable."));
        if (!"BROUILLON".equals(t.getStatut())) {
            throw new RegleMetierException("Ce transfert est déjà expédié.");
        }
        List<LigneTransfert> ls = lignes.findByTransfert_IdOrderByIdAsc(transfertId);
        if (ls.isEmpty()) {
            throw new RegleMetierException("Ajoutez au moins une ligne avant d'expédier.");
        }
        Utilisateur u = courant.utilisateur().orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
        for (LigneTransfert l : ls) {
            BigDecimal dispo = nz(stocks.quantiteEnStock(l.getArticle().getId(), t.getDepotSource().getId()));
            if (dispo.compareTo(l.getQuantiteEnvoyee()) < 0) {
                throw new RegleMetierException("Stock insuffisant pour « " + l.getArticle().getDesignation() + " » au dépôt "
                        + t.getDepotSource().getNom() + " : disponible " + dispo.stripTrailingZeros().toPlainString() + ".");
            }
        }
        for (LigneTransfert l : ls) {
            mouvements.save(mouvement(t, l, l.getQuantiteEnvoyee(), u, true));
        }
        mouvements.flush();
        t.setStatut("EXPEDIE");
        t.setDateEnvoi(LocalDateTime.now());
        Transfert res = transferts.saveAndFlush(t);
        journal.journaliser("EXPEDITION", "Transfert", res.getId());
        return res;
    }

    /** Réception au dépôt d'arrivée, avec les quantités réellement reçues (écarts éventuels conservés). */
    @Transactional
    public Transfert receptionner(Long transfertId, List<LigneTransfert> saisies) {
        Transfert t = transferts.findById(transfertId).orElseThrow(() -> new RegleMetierException("Transfert introuvable."));
        if (!"EXPEDIE".equals(t.getStatut())) {
            throw new RegleMetierException("Seul un transfert expédié peut être réceptionné.");
        }
        Utilisateur u = courant.utilisateur().orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
        int i = 0;
        for (LigneTransfert s : saisies) {
            i++;
            LigneTransfert l = lignes.findById(s.getId()).orElseThrow();
            BigDecimal recu = s.getQuantiteRecue() == null ? l.getQuantiteEnvoyee() : s.getQuantiteRecue();
            if (recu.signum() < 0 || recu.compareTo(l.getQuantiteEnvoyee()) > 0) {
                throw new RegleMetierException("Ligne " + i + " : quantité reçue entre 0 et la quantité envoyée ("
                        + l.getQuantiteEnvoyee().stripTrailingZeros().toPlainString() + ").");
            }
            l.setQuantiteRecue(recu);
            lignes.save(l);
            if (recu.signum() > 0) {
                mouvements.save(mouvement(t, l, recu, u, false));
            }
        }
        lignes.flush();
        mouvements.flush();
        t.setStatut("RECU");
        t.setDateReception(LocalDateTime.now());
        Transfert res = transferts.saveAndFlush(t);
        journal.journaliser("RECEPTION", "Transfert", res.getId());
        return res;
    }

    /** Annulation d'un transfert encore en brouillon. */
    @Transactional
    public Transfert annuler(Long transfertId) {
        Transfert t = transferts.findById(transfertId).orElseThrow(() -> new RegleMetierException("Transfert introuvable."));
        if (!"BROUILLON".equals(t.getStatut())) {
            throw new RegleMetierException("Seul un transfert en brouillon peut être annulé.");
        }
        t.setStatut("ANNULE");
        return transferts.saveAndFlush(t);
    }
}
