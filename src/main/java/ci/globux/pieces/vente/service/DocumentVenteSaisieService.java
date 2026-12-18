package ci.globux.pieces.vente.service;

import ci.globux.pieces.catalogue.depot.CategoriePrixRepository;
import ci.globux.pieces.catalogue.depot.PrixArticleRepository;
import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.catalogue.entite.PrixArticle;
import ci.globux.pieces.commun.JournalService;
import ci.globux.pieces.commun.Numerotation;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.depot.DepotRepository;
import ci.globux.pieces.referentiel.depot.MagasinRepository;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.securite.UtilisateurCourant;
import ci.globux.pieces.stock.depot.MouvementStockRepository;
import ci.globux.pieces.stock.depot.StockRepository;
import ci.globux.pieces.stock.entite.MouvementStock;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.caisse.depot.SessionCaisseRepository;
import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.vente.depot.AffectationReglementRepository;
import ci.globux.pieces.vente.depot.DocumentVenteRepository;
import ci.globux.pieces.vente.depot.ReglementRepository;
import ci.globux.pieces.vente.entite.AffectationReglement;
import ci.globux.pieces.vente.entite.Reglement;
import ci.globux.pieces.vente.depot.LigneDocumentVenteRepository;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Saisie d'un document de vente (devis, commande, bon de livraison, facture, avoir, ticket)
 * avec ses lignes, dans une seule transaction.
 */
@Service
@Transactional(readOnly = true)
public class DocumentVenteSaisieService {

    public static final Map<String, String> PREFIXES = Map.of(
            "DEVIS", "DEV", "COMMANDE", "CMD", "BON_LIVRAISON", "BL",
            "FACTURE", "FAC", "AVOIR", "AV", "TICKET", "TK");
    private static final Set<String> TYPES_FISCAUX = Set.of("FACTURE", "AVOIR", "TICKET");
    private static final BigDecimal CENT = new BigDecimal("100");

    private final DocumentVenteRepository documents;
    private final LigneDocumentVenteRepository lignes;
    private final PrixArticleRepository prix;
    private final CategoriePrixRepository categories;
    private final DepotRepository depots;
    private final MagasinRepository magasins;
    private final StockRepository stocks;
    private final MouvementStockRepository mouvements;
    private final UtilisateurCourant courant;
    private final Numerotation numerotation;
    private final JournalService journal;
    private final ReglementRepository reglements;
    private final AffectationReglementRepository affectations;
    private final SessionCaisseRepository sessions;

    public DocumentVenteSaisieService(DocumentVenteRepository documents, LigneDocumentVenteRepository lignes,
                                      PrixArticleRepository prix, CategoriePrixRepository categories,
                                      DepotRepository depots, MagasinRepository magasins, StockRepository stocks,
                                      MouvementStockRepository mouvements, UtilisateurCourant courant,
                                      Numerotation numerotation, JournalService journal,
                                      ReglementRepository reglements, AffectationReglementRepository affectations,
                                      SessionCaisseRepository sessions) {
        this.documents = documents;
        this.lignes = lignes;
        this.prix = prix;
        this.categories = categories;
        this.depots = depots;
        this.magasins = magasins;
        this.stocks = stocks;
        this.mouvements = mouvements;
        this.courant = courant;
        this.numerotation = numerotation;
        this.journal = journal;
        this.reglements = reglements;
        this.affectations = affectations;
        this.sessions = sessions;
    }

    // ------------------------------------------------------------------ préparation

    public DocumentVente nouveau(String type) {
        DocumentVente d = new DocumentVente();
        d.setType(type == null ? "FACTURE" : type);
        Optional<Utilisateur> u = courant.utilisateur();
        u.ifPresent(d::setVendeur);
        Magasin magasin = u.map(Utilisateur::getMagasin)
                .orElseGet(() -> magasins.findAll(Sort.by("id")).stream().findFirst().orElse(null));
        d.setMagasin(magasin);
        return d;
    }

    public List<LigneDocumentVente> lignesDe(DocumentVente d) {
        if (d == null || d.getId() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(lignes.findByDocumentVente_IdOrderByIdAsc(d.getId()));
    }

    public LigneDocumentVente nouvelleLigne(DocumentVente d) {
        LigneDocumentVente l = new LigneDocumentVente();
        l.setQuantite(BigDecimal.ONE);
        l.setPrixUnitaireHt(BigDecimal.ZERO);
        l.setRemisePct(BigDecimal.ZERO);
        l.setDepot(depotParDefaut(d.getMagasin()));
        return l;
    }

    /** Après le choix de l'article : désignation, TVA, coût (CUMP) et prix selon la catégorie du client. */
    public void appliquerArticle(DocumentVente d, LigneDocumentVente l) {
        Article a = l.getArticle();
        if (a == null) {
            return;
        }
        l.setDesignation(a.getDesignation());
        l.setTaxe(a.getTaxe());
        l.setCoutUnitaire(a.getCump() == null ? BigDecimal.ZERO : a.getCump());
        l.setPrixUnitaireHt(prixDeVente(a, d.getClient()));
        if (l.getDepot() == null) {
            l.setDepot(depotParDefaut(d.getMagasin()));
        }
    }

    /** Prix en vigueur pour la catégorie du client (Public par défaut), sinon CUMP × coefficient de la catégorie. */
    public BigDecimal prixDeVente(Article a, Client client) {
        CategoriePrix categorie = client != null && client.getCategoriePrix() != null
                ? client.getCategoriePrix()
                : categories.findByCode("PUBLIC").orElse(null);
        if (categorie == null) {
            return BigDecimal.ZERO;
        }
        List<PrixArticle> valides = prix.prixValides(a.getId(), categorie.getId(), LocalDate.now());
        if (!valides.isEmpty()) {
            return valides.get(0).getPrixHt();
        }
        if (categorie.getCoefficientDefaut() != null && a.getCump() != null) {
            return a.getCump().multiply(categorie.getCoefficientDefaut()).setScale(0, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private Depot depotParDefaut(Magasin magasin) {
        if (magasin == null) {
            return null;
        }
        return depots.findByMagasin_IdAndActifTrueOrderByIdAsc(magasin.getId()).stream()
                .filter(dep -> "VENTE".equals(dep.getType())).findFirst()
                .orElseGet(() -> depots.findByMagasin_IdAndActifTrueOrderByIdAsc(magasin.getId()).stream()
                        .findFirst().orElse(null));
    }

    // ------------------------------------------------------------------ calculs

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    public static BigDecimal brut(LigneDocumentVente l) {
        return nz(l.getQuantite()).multiply(nz(l.getPrixUnitaireHt()));
    }

    public static BigDecimal remise(LigneDocumentVente l) {
        return brut(l).multiply(nz(l.getRemisePct())).divide(CENT, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal montantHt(LigneDocumentVente l) {
        return brut(l).setScale(2, RoundingMode.HALF_UP).subtract(remise(l));
    }

    public static BigDecimal tva(LigneDocumentVente l) {
        BigDecimal taux = l.getTaxe() == null ? BigDecimal.ZERO : nz(l.getTaxe().getTaux());
        return montantHt(l).multiply(taux).divide(CENT, 2, RoundingMode.HALF_UP);
    }

    public static void calculerTotaux(DocumentVente d, List<LigneDocumentVente> ls) {
        BigDecimal ht = BigDecimal.ZERO;
        BigDecimal rem = BigDecimal.ZERO;
        BigDecimal taxes = BigDecimal.ZERO;
        for (LigneDocumentVente l : ls) {
            ht = ht.add(montantHt(l));
            rem = rem.add(remise(l));
            taxes = taxes.add(tva(l));
        }
        d.setTotalHt(ht);
        d.setTotalRemise(rem);
        d.setTotalTva(taxes);
        d.setTotalTtc(ht.add(taxes));
    }

    public static boolean estVerrouille(DocumentVente d) {
        return d != null && d.getId() != null && !"BROUILLON".equals(d.getStatut());
    }

    // ------------------------------------------------------------------ enregistrement

    /** Enregistre l'en-tête et toutes les lignes ; attribue le numéro au premier enregistrement. */
    @Transactional
    public DocumentVente enregistrer(DocumentVente d, List<LigneDocumentVente> ls, List<LigneDocumentVente> supprimees) {
        if (d.getId() != null) {
            DocumentVente enBase = documents.findById(d.getId())
                    .orElseThrow(() -> new RegleMetierException("Ce document n'existe plus."));
            if (!"BROUILLON".equals(enBase.getStatut())) {
                throw new RegleMetierException("Le document " + enBase.getNumero()
                        + " est validé : il ne peut plus être modifié. Établissez un avoir si nécessaire.");
            }
        }
        if (d.getMagasin() == null) {
            throw new RegleMetierException("Choisissez le magasin.");
        }
        if (d.getVendeur() == null) {
            throw new RegleMetierException("Choisissez le vendeur.");
        }
        controlerLignes(ls);
        boolean nouveau = d.getId() == null;
        if (d.getNumero() == null || d.getNumero().isBlank()) {
            d.setNumero(numerotation.prochain("document_vente", PREFIXES.getOrDefault(d.getType(), "DOC")));
        }
        calculerTotaux(d, ls);
        DocumentVente resultat = documents.saveAndFlush(d);
        for (LigneDocumentVente s : supprimees) {
            if (s.getId() != null) {
                lignes.deleteById(s.getId());
            }
        }
        for (LigneDocumentVente l : ls) {
            l.setDocumentVente(resultat);
        }
        lignes.saveAllAndFlush(ls);
        journal.journaliser(nouveau ? "CREATION" : "MODIFICATION", "DocumentVente", resultat.getId());
        return resultat;
    }

    private void controlerLignes(List<LigneDocumentVente> ls) {
        Optional<Utilisateur> u = courant.utilisateur();
        BigDecimal plafond = u.map(Utilisateur::getPlafondRemisePct).orElse(BigDecimal.ZERO);
        boolean responsable = courant.aUnRole("ADMIN", "GERANT");
        int i = 0;
        for (LigneDocumentVente l : ls) {
            i++;
            if (l.getArticle() == null) {
                throw new RegleMetierException("Ligne " + i + " : choisissez un article.");
            }
            if (l.getQuantite() == null || l.getQuantite().signum() <= 0) {
                throw new RegleMetierException("Ligne " + i + " : la quantité doit être supérieure à 0.");
            }
            if (l.getPrixUnitaireHt() == null || l.getPrixUnitaireHt().signum() < 0) {
                throw new RegleMetierException("Ligne " + i + " : le prix unitaire est invalide.");
            }
            if (l.getDepot() == null) {
                throw new RegleMetierException("Ligne " + i + " : choisissez le dépôt de sortie.");
            }
            if (l.getDesignation() == null || l.getDesignation().isBlank()) {
                l.setDesignation(l.getArticle().getDesignation());
            }
            if (l.getCoutUnitaire() == null) {
                l.setCoutUnitaire(nz(l.getArticle().getCump()));
            }
            // RG04 : remise au-delà du plafond du vendeur
            BigDecimal remisePct = nz(l.getRemisePct());
            if (remisePct.compareTo(nz(plafond)) > 0) {
                if (!responsable) {
                    throw new RegleMetierException("Ligne " + i + " : remise de " + remisePct.stripTrailingZeros().toPlainString()
                            + " % supérieure à votre plafond (" + nz(plafond).stripTrailingZeros().toPlainString()
                            + " %). Faites valider par un gérant.");
                }
                u.ifPresent(l::setRemiseValideePar);
            }
            // RG05 : prix net unitaire inférieur au prix plancher
            BigDecimal plancher = l.getArticle().getPrixPlancher();
            BigDecimal net = nz(l.getPrixUnitaireHt()).multiply(BigDecimal.ONE.subtract(remisePct.divide(CENT, 6, RoundingMode.HALF_UP)));
            if (plancher != null && net.compareTo(plancher) < 0) {
                throw new RegleMetierException("Ligne " + i + " : prix net (" + net.setScale(0, RoundingMode.HALF_UP).toPlainString()
                        + " FCFA) inférieur au prix plancher de l'article (" + plancher.setScale(0, RoundingMode.HALF_UP).toPlainString() + " FCFA).");
            }
        }
    }

    // ------------------------------------------------------------------ validation

    /**
     * Valide le document : il devient non modifiable.
     * Facture et ticket : sortie de stock (contrôle du stock disponible). Avoir : retour en stock.
     */
    @Transactional
    public DocumentVente valider(Long documentId) {
        DocumentVente d = documents.findById(documentId)
                .orElseThrow(() -> new RegleMetierException("Ce document n'existe plus."));
        if (!"BROUILLON".equals(d.getStatut())) {
            throw new RegleMetierException("Le document " + d.getNumero() + " est déjà validé.");
        }
        List<LigneDocumentVente> ls = lignes.findByDocumentVente_IdOrderByIdAsc(documentId);
        if (ls.isEmpty()) {
            throw new RegleMetierException("Ajoutez au moins une ligne avant de valider.");
        }
        String typeMouvement = switch (d.getType()) {
            case "FACTURE", "TICKET" -> "SORTIE_VENTE";
            case "AVOIR" -> "RETOUR_CLIENT";
            default -> null;
        };
        if ("SORTIE_VENTE".equals(typeMouvement)) {
            for (LigneDocumentVente l : ls) {   // RG01 : pas de vente sans stock
                BigDecimal dispo = nz(stocks.quantiteEnStock(l.getArticle().getId(), l.getDepot().getId()));
                if (dispo.compareTo(l.getQuantite()) < 0 && !courant.aUnRole("ADMIN", "GERANT")) {
                    throw new RegleMetierException("Stock insuffisant pour « " + l.getDesignation() + " » au dépôt "
                            + l.getDepot().getNom() + " : disponible " + dispo.stripTrailingZeros().toPlainString()
                            + ", demandé " + l.getQuantite().stripTrailingZeros().toPlainString() + ".");
                }
            }
        }
        d.setStatut("VALIDE");
        if (d.getDateEcheance() == null && d.getClient() != null && d.getClient().getDelaiPaiementJours() != null
                && TYPES_FISCAUX.contains(d.getType())) {
            d.setDateEcheance(LocalDate.now().plusDays(d.getClient().getDelaiPaiementJours()));
        }
        DocumentVente resultat = documents.saveAndFlush(d);
        if (typeMouvement != null) {
            Utilisateur u = courant.utilisateur()
                    .orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
            for (LigneDocumentVente l : ls) {
                MouvementStock m = new MouvementStock();
                m.setType(typeMouvement);
                m.setArticle(l.getArticle());
                m.setDepot(l.getDepot());
                m.setQuantite("SORTIE_VENTE".equals(typeMouvement) ? l.getQuantite().negate() : l.getQuantite());
                m.setCoutUnitaire(nz(l.getCoutUnitaire()));
                m.setDocumentType(d.getType());
                m.setDocumentId(d.getId());
                m.setUtilisateur(u);
                mouvements.save(m);       // le trigger PostgreSQL met à jour la table stock
            }
            mouvements.flush();
        }
        journal.journaliser("VALIDATION", "DocumentVente", resultat.getId());
        return resultat;
    }

    // ------------------------------------------------------------------ encaissement

    private static final Set<String> MODES_AVEC_REFERENCE =
            Set.of("ORANGE_MONEY", "MTN_MOMO", "MOOV_MONEY", "WAVE", "CHEQUE", "VIREMENT", "CARTE");

    public static boolean estEncaissable(DocumentVente d) {
        return d != null && d.getId() != null && Set.of("FACTURE", "TICKET").contains(d.getType())
                && Set.of("VALIDE", "PARTIEL").contains(d.getStatut());
    }

    public List<AffectationReglement> reglementsDe(DocumentVente d) {
        return d == null || d.getId() == null ? List.of() : affectations.findByDocumentVente_IdOrderByIdAsc(d.getId());
    }

    /**
     * Encaisse tout ou partie d'une facture / d'un ticket validé : crée le règlement, l'affecte au document
     * et met à jour le montant réglé et le statut (PARTIEL ou PAYE).
     */
    @Transactional
    public Reglement encaisser(Long documentId, ModePaiement mode, BigDecimal montant, String reference) {
        DocumentVente d = documents.findById(documentId)
                .orElseThrow(() -> new RegleMetierException("Ce document n'existe plus."));
        if (!Set.of("FACTURE", "TICKET").contains(d.getType())) {
            throw new RegleMetierException("Seuls les factures et les tickets peuvent être encaissés.");
        }
        if ("BROUILLON".equals(d.getStatut())) {
            throw new RegleMetierException("Validez d'abord le document.");
        }
        if ("PAYE".equals(d.getStatut())) {
            throw new RegleMetierException("Ce document est déjà entièrement réglé.");
        }
        if (mode == null) {
            throw new RegleMetierException("Choisissez le mode de paiement.");
        }
        if (montant == null || montant.signum() <= 0) {
            throw new RegleMetierException("Le montant encaissé doit être supérieur à 0.");
        }
        BigDecimal reste = nz(d.getTotalTtc()).subtract(nz(d.getMontantRegle()));
        if (montant.compareTo(reste) > 0) {
            throw new RegleMetierException("Montant supérieur au reste dû (" + reste.setScale(0, RoundingMode.HALF_UP).toPlainString() + " FCFA).");
        }
        if (MODES_AVEC_REFERENCE.contains(mode.getCode()) && (reference == null || reference.isBlank())) {
            throw new RegleMetierException("Saisissez la référence de la transaction (" + mode.getLibelle() + ").");
        }
        Utilisateur u = courant.utilisateur()
                .orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
        Reglement r = new Reglement();
        r.setNumero(numerotation.prochain("reglement", "RG"));
        r.setClient(d.getClient());
        r.setModePaiement(mode);
        r.setMontant(montant);
        r.setReferenceTransaction(reference == null || reference.isBlank() ? null : reference.trim());
        r.setSessionCaisse(sessions.findFirstByCaissier_IdAndStatutOrderByIdDesc(u.getId(), "OUVERTE")
                .orElseThrow(() -> new RegleMetierException(
                        "Aucune caisse ouverte : ouvrez votre caisse (menu Caisse › Ma caisse) avant d'encaisser.")));
        r = reglements.saveAndFlush(r);

        AffectationReglement a = new AffectationReglement();
        a.setReglement(r);
        a.setDocumentVente(d);
        a.setMontant(montant);
        affectations.save(a);

        BigDecimal regle = nz(d.getMontantRegle()).add(montant);
        d.setMontantRegle(regle);
        d.setStatut(regle.compareTo(nz(d.getTotalTtc())) >= 0 ? "PAYE" : "PARTIEL");
        documents.saveAndFlush(d);
        journal.journaliser("ENCAISSEMENT", "DocumentVente", d.getId());
        return r;
    }
}
