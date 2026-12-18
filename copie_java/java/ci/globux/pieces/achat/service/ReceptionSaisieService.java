package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.CommandeAchatRepository;
import ci.globux.pieces.achat.depot.FraisImportRepository;
import ci.globux.pieces.achat.depot.LigneCommandeAchatRepository;
import ci.globux.pieces.achat.depot.LigneReceptionRepository;
import ci.globux.pieces.achat.depot.ReceptionRepository;
import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.achat.entite.LigneReception;
import ci.globux.pieces.achat.entite.Reception;
import ci.globux.pieces.commun.JournalService;
import ci.globux.pieces.commun.Numerotation;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.securite.UtilisateurCourant;
import ci.globux.pieces.stock.depot.MouvementStockRepository;
import ci.globux.pieces.stock.entite.MouvementStock;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Réception d'une commande fournisseur (en-tête + lignes) : préremplissage des quantités restantes,
 * répartition des frais d'approche du dossier d'importation, puis validation (entrée en stock + CUMP).
 */
@Service
@Transactional(readOnly = true)
public class ReceptionSaisieService {

    private final ReceptionRepository receptions;
    private final LigneReceptionRepository lignes;
    private final CommandeAchatRepository commandes;
    private final LigneCommandeAchatRepository lignesCommande;
    private final FraisImportRepository frais;
    private final MouvementStockRepository mouvements;
    private final UtilisateurCourant courant;
    private final Numerotation numerotation;
    private final JournalService journal;

    public ReceptionSaisieService(ReceptionRepository receptions, LigneReceptionRepository lignes,
                                  CommandeAchatRepository commandes, LigneCommandeAchatRepository lignesCommande,
                                  FraisImportRepository frais, MouvementStockRepository mouvements,
                                  UtilisateurCourant courant, Numerotation numerotation, JournalService journal) {
        this.receptions = receptions;
        this.lignes = lignes;
        this.commandes = commandes;
        this.lignesCommande = lignesCommande;
        this.frais = frais;
        this.mouvements = mouvements;
        this.courant = courant;
        this.numerotation = numerotation;
        this.journal = journal;
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    public static boolean estVerrouillee(Reception r) {
        return r != null && r.getId() != null && "VALIDEE".equals(r.getStatut());
    }

    public Reception nouvelle() {
        Reception r = new Reception();
        courant.utilisateur().ifPresent(r::setRecuPar);
        r.setDateReception(LocalDateTime.now());
        return r;
    }

    public List<CommandeAchat> commandesAReceptionner(String q) {
        return commandes.aReceptionner(q == null ? "" : q.trim(), PageRequest.of(0, 20));
    }

    public List<LigneReception> lignesDe(Reception r) {
        return r == null || r.getId() == null ? new ArrayList<>() : new ArrayList<>(lignes.findByReception_IdOrderByIdAsc(r.getId()));
    }

    /** Quantité restant à recevoir sur une ligne de commande. */
    public static BigDecimal restant(LigneCommandeAchat lc) {
        return nz(lc.getQuantite()).subtract(nz(lc.getQuantiteRecue())).max(BigDecimal.ZERO);
    }

    /** Une ligne de réception par ligne de commande non soldée, au prix d'achat converti en FCFA. */
    public List<LigneReception> lignesDepuisCommande(Reception r) {
        List<LigneReception> res = new ArrayList<>();
        CommandeAchat c = r.getCommandeAchat();
        if (c == null) {
            return res;
        }
        BigDecimal taux = c.getTauxChange() == null ? BigDecimal.ONE : c.getTauxChange();
        for (LigneCommandeAchat lc : lignesCommande.findByCommandeAchat_IdOrderByIdAsc(c.getId())) {
            BigDecimal reste = restant(lc);
            if (reste.signum() <= 0) {
                continue;
            }
            LigneReception l = new LigneReception();
            l.setLigneCommande(lc);
            l.setArticle(lc.getArticle());
            l.setQuantite(reste);
            l.setPrixAchatXof(nz(lc.getPrixUnitaireDevise()).multiply(taux).setScale(2, RoundingMode.HALF_UP));
            l.setFraisApprocheUnitaire(BigDecimal.ZERO);
            res.add(l);
        }
        return res;
    }

    /**
     * Répartit le total des frais du dossier d'importation (fret, douane, transit…) sur les lignes reçues,
     * au prorata de la valeur, du poids ou de la quantité de toutes les lignes commandées du dossier.
     */
    public void repartirFrais(Reception r, List<LigneReception> ls) {
        CommandeAchat c = r.getCommandeAchat();
        DossierImport dossier = c == null ? null : c.getDossierImport();
        if (dossier == null) {
            throw new RegleMetierException("Cette commande n'est rattachée à aucun dossier d'importation.");
        }
        BigDecimal totalFrais = nz(frais.totalFrais(dossier.getId()));
        if (totalFrais.signum() == 0) {
            throw new RegleMetierException("Aucun frais saisi pour le dossier " + dossier.getNumero() + ".");
        }
        String cle = dossier.getCleRepartition() == null ? "VALEUR" : dossier.getCleRepartition();
        Map<Long, BigDecimal> base = new HashMap<>();
        BigDecimal totalBase = BigDecimal.ZERO;
        for (LigneCommandeAchat lc : lignesCommande.duDossier(dossier.getId())) {
            BigDecimal b = baseRepartition(cle, lc, lc.getQuantite());
            base.put(lc.getId(), b);
            totalBase = totalBase.add(b);
        }
        if (totalBase.signum() == 0) {
            throw new RegleMetierException("Base de répartition nulle (clé " + cle + ") : vérifiez les poids ou les prix des articles.");
        }
        for (LigneReception l : ls) {
            LigneCommandeAchat lc = l.getLigneCommande();
            if (lc == null || nz(lc.getQuantite()).signum() == 0) {
                continue;
            }
            // frais de la ligne de commande entière, puis par unité
            BigDecimal fraisLigne = totalFrais.multiply(base.getOrDefault(lc.getId(), BigDecimal.ZERO))
                    .divide(totalBase, 6, RoundingMode.HALF_UP);
            l.setFraisApprocheUnitaire(fraisLigne.divide(lc.getQuantite(), 2, RoundingMode.HALF_UP));
        }
    }

    private static BigDecimal baseRepartition(String cle, LigneCommandeAchat lc, BigDecimal q) {
        BigDecimal taux = lc.getCommandeAchat().getTauxChange() == null ? BigDecimal.ONE : lc.getCommandeAchat().getTauxChange();
        switch (cle) {
            case "POIDS":
                return nz(q).multiply(nz(lc.getArticle().getPoidsKg()));
            case "QUANTITE":
                return nz(q);
            default:   // VALEUR (et VOLUME, faute de volume renseigné sur les articles)
                return nz(q).multiply(nz(lc.getPrixUnitaireDevise())).multiply(taux);
        }
    }

    private void controler(Reception r, List<LigneReception> ls, boolean pourValidation) {
        if (r.getCommandeAchat() == null) {
            throw new RegleMetierException("Choisissez la commande fournisseur.");
        }
        if (r.getDepot() == null) {
            throw new RegleMetierException("Choisissez le dépôt de réception.");
        }
        if (pourValidation && ls.isEmpty()) {
            throw new RegleMetierException("Aucune ligne à réceptionner.");
        }
        int i = 0;
        for (LigneReception l : ls) {
            i++;
            if (l.getLigneCommande() == null || l.getArticle() == null) {
                throw new RegleMetierException("Ligne " + i + " : ligne de commande manquante.");
            }
            if (l.getQuantite() == null || l.getQuantite().signum() <= 0) {
                throw new RegleMetierException("Ligne " + i + " : la quantité reçue doit être supérieure à 0.");
            }
            BigDecimal reste = restant(lignesCommande.findById(l.getLigneCommande().getId()).orElse(l.getLigneCommande()));
            if (l.getQuantite().compareTo(reste) > 0) {
                throw new RegleMetierException("Ligne " + i + " (" + l.getArticle().getDesignation() + ") : quantité reçue supérieure au reste à recevoir ("
                        + reste.stripTrailingZeros().toPlainString() + ").");
            }
            if (l.getPrixAchatXof() == null || l.getPrixAchatXof().signum() < 0) {
                throw new RegleMetierException("Ligne " + i + " : prix d'achat invalide.");
            }
            if (l.getFraisApprocheUnitaire() == null) {
                l.setFraisApprocheUnitaire(BigDecimal.ZERO);
            }
        }
    }

    @Transactional
    public Reception enregistrer(Reception r, List<LigneReception> ls, List<LigneReception> supprimees) {
        if (r.getId() != null) {
            Reception enBase = receptions.findById(r.getId()).orElseThrow(() -> new RegleMetierException("Réception introuvable."));
            if ("VALIDEE".equals(enBase.getStatut())) {
                throw new RegleMetierException("La réception " + enBase.getNumero() + " est validée : elle n'est plus modifiable.");
            }
        }
        if (r.getRecuPar() == null) {
            courant.utilisateur().ifPresent(r::setRecuPar);
        }
        controler(r, ls, false);
        boolean nouvelle = r.getId() == null;
        if (r.getNumero() == null || r.getNumero().isBlank()) {
            r.setNumero(numerotation.prochain("reception", "REC"));
        }
        Reception res = receptions.saveAndFlush(r);
        for (LigneReception s : supprimees) {
            if (s.getId() != null) {
                lignes.deleteById(s.getId());
            }
        }
        for (LigneReception l : ls) {
            l.setReception(res);
        }
        lignes.saveAllAndFlush(ls);
        journal.journaliser(nouvelle ? "CREATION" : "MODIFICATION", "Reception", res.getId());
        return res;
    }

    /** Valide : entrées en stock (ENTREE_ACHAT au coût de revient), quantités reçues et statut de la commande. */
    @Transactional
    public Reception valider(Long receptionId) {
        Reception r = receptions.findById(receptionId).orElseThrow(() -> new RegleMetierException("Réception introuvable."));
        if ("VALIDEE".equals(r.getStatut())) {
            throw new RegleMetierException("Cette réception est déjà validée.");
        }
        List<LigneReception> ls = lignes.findByReception_IdOrderByIdAsc(receptionId);
        controler(r, ls, true);
        Utilisateur u = courant.utilisateur().orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
        for (LigneReception l : ls) {
            MouvementStock m = new MouvementStock();
            m.setType("ENTREE_ACHAT");
            m.setArticle(l.getArticle());
            m.setDepot(r.getDepot());
            m.setEmplacement(l.getEmplacement());
            m.setQuantite(l.getQuantite());
            m.setCoutUnitaire(nz(l.getPrixAchatXof()).add(nz(l.getFraisApprocheUnitaire())));
            m.setDocumentType("RECEPTION");
            m.setDocumentId(r.getId());
            m.setUtilisateur(u);
            mouvements.save(m);       // trigger : stock + recalcul du CUMP
            LigneCommandeAchat lc = lignesCommande.findById(l.getLigneCommande().getId()).orElseThrow();
            lc.setQuantiteRecue(nz(lc.getQuantiteRecue()).add(l.getQuantite()));
            lignesCommande.save(lc);
        }
        mouvements.flush();
        lignesCommande.flush();
        CommandeAchat c = commandes.findById(r.getCommandeAchat().getId()).orElseThrow();
        boolean tout = lignesCommande.findByCommandeAchat_IdOrderByIdAsc(c.getId()).stream().allMatch(lc -> restant(lc).signum() == 0);
        c.setStatut(tout ? "RECUE" : "PARTIELLE");
        commandes.saveAndFlush(c);
        r.setStatut("VALIDEE");
        Reception res = receptions.saveAndFlush(r);
        journal.journaliser("VALIDATION", "Reception", res.getId());
        return res;
    }
}
