package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.CommandeAchatRepository;
import ci.globux.pieces.achat.depot.LigneCommandeAchatRepository;
import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.commun.JournalService;
import ci.globux.pieces.commun.Numerotation;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.depot.DeviseRepository;
import ci.globux.pieces.referentiel.entite.Devise;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saisie d'une commande fournisseur avec ses lignes, dans une seule transaction. */
@Service
@Transactional(readOnly = true)
public class CommandeAchatSaisieService {

    private static final Set<String> STATUTS_VERROUILLES = Set.of("RECUE", "ANNULEE");

    private final CommandeAchatRepository commandes;
    private final LigneCommandeAchatRepository lignes;
    private final DeviseRepository devises;
    private final Numerotation numerotation;
    private final JournalService journal;

    public CommandeAchatSaisieService(CommandeAchatRepository commandes, LigneCommandeAchatRepository lignes,
                                      DeviseRepository devises, Numerotation numerotation, JournalService journal) {
        this.commandes = commandes;
        this.lignes = lignes;
        this.devises = devises;
        this.numerotation = numerotation;
        this.journal = journal;
    }

    public CommandeAchat nouvelle() {
        CommandeAchat c = new CommandeAchat();
        devises.findById("XOF").ifPresent(c::setDevise);
        c.setTauxChange(BigDecimal.ONE);
        return c;
    }

    public List<LigneCommandeAchat> lignesDe(CommandeAchat c) {
        if (c == null || c.getId() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(lignes.findByCommandeAchat_IdOrderByIdAsc(c.getId()));
    }

    public LigneCommandeAchat nouvelleLigne() {
        LigneCommandeAchat l = new LigneCommandeAchat();
        l.setQuantite(BigDecimal.ONE);
        l.setPrixUnitaireDevise(BigDecimal.ZERO);
        l.setQuantiteRecue(BigDecimal.ZERO);
        return l;
    }

    /** Après le choix du fournisseur : sa devise et le taux de change courant. */
    public void appliquerFournisseur(CommandeAchat c) {
        if (c.getFournisseur() != null && c.getFournisseur().getDevise() != null) {
            Devise devise = c.getFournisseur().getDevise();
            c.setDevise(devise);
            c.setTauxChange(devise.getTauxVersXof());
        }
    }

    /** Après le choix de la devise : taux de change courant. */
    public void appliquerDevise(CommandeAchat c) {
        if (c.getDevise() != null) {
            c.setTauxChange(c.getDevise().getTauxVersXof());
        }
    }

    public static BigDecimal montant(LigneCommandeAchat l) {
        BigDecimal q = l.getQuantite() == null ? BigDecimal.ZERO : l.getQuantite();
        BigDecimal p = l.getPrixUnitaireDevise() == null ? BigDecimal.ZERO : l.getPrixUnitaireDevise();
        return q.multiply(p).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal total(List<LigneCommandeAchat> ls) {
        return ls.stream().map(CommandeAchatSaisieService::montant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static boolean estVerrouillee(CommandeAchat c) {
        return c != null && c.getId() != null && STATUTS_VERROUILLES.contains(c.getStatut());
    }

    @Transactional
    public CommandeAchat enregistrer(CommandeAchat c, List<LigneCommandeAchat> ls, List<LigneCommandeAchat> supprimees) {
        if (c.getId() != null) {
            CommandeAchat enBase = commandes.findById(c.getId())
                    .orElseThrow(() -> new RegleMetierException("Cette commande n'existe plus."));
            if (STATUTS_VERROUILLES.contains(enBase.getStatut())) {
                throw new RegleMetierException("La commande " + enBase.getNumero() + " est " + enBase.getStatut().toLowerCase()
                        + " : elle ne peut plus être modifiée.");
            }
        }
        if (c.getFournisseur() == null) {
            throw new RegleMetierException("Choisissez le fournisseur.");
        }
        if (c.getDevise() == null) {
            throw new RegleMetierException("Choisissez la devise.");
        }
        int i = 0;
        for (LigneCommandeAchat l : ls) {
            i++;
            if (l.getArticle() == null) {
                throw new RegleMetierException("Ligne " + i + " : choisissez un article.");
            }
            if (l.getQuantite() == null || l.getQuantite().signum() <= 0) {
                throw new RegleMetierException("Ligne " + i + " : la quantité doit être supérieure à 0.");
            }
            if (l.getPrixUnitaireDevise() == null || l.getPrixUnitaireDevise().signum() < 0) {
                throw new RegleMetierException("Ligne " + i + " : le prix unitaire est invalide.");
            }
            if (l.getQuantiteRecue() == null) {
                l.setQuantiteRecue(BigDecimal.ZERO);
            }
        }
        for (LigneCommandeAchat s : supprimees) {
            if (s.getId() != null && s.getQuantiteRecue() != null && s.getQuantiteRecue().signum() > 0) {
                throw new RegleMetierException("Impossible de supprimer une ligne déjà reçue (partiellement ou totalement).");
            }
        }
        boolean nouvelle = c.getId() == null;
        if (c.getNumero() == null || c.getNumero().isBlank()) {
            c.setNumero(numerotation.prochain("commande_achat", "CA"));
        }
        c.setTotalDevise(total(ls));
        CommandeAchat resultat = commandes.saveAndFlush(c);
        for (LigneCommandeAchat s : supprimees) {
            if (s.getId() != null) {
                lignes.deleteById(s.getId());
            }
        }
        for (LigneCommandeAchat l : ls) {
            l.setCommandeAchat(resultat);
        }
        lignes.saveAllAndFlush(ls);
        journal.journaliser(nouvelle ? "CREATION" : "MODIFICATION", "CommandeAchat", resultat.getId());
        return resultat;
    }
}
