package ci.globux.pieces.caisse.service;

import ci.globux.pieces.caisse.depot.CaisseRepository;
import ci.globux.pieces.caisse.depot.MouvementCaisseRepository;
import ci.globux.pieces.caisse.depot.SessionCaisseRepository;
import ci.globux.pieces.caisse.entite.Caisse;
import ci.globux.pieces.caisse.entite.MouvementCaisse;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.commun.JournalService;
import ci.globux.pieces.commun.RegleMetierException;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.securite.UtilisateurCourant;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ouverture, suivi et clôture des sessions de caisse (RG12 : une session ouverte par caisse et par caissier).
 */
@Service
@Transactional(readOnly = true)
public class CaisseSessionService {

    public static final List<String> TYPES_MOUVEMENT = List.of("DEPENSE", "APPORT", "RETRAIT", "VERSEMENT_BANQUE");
    private static final String OUVERTE = "OUVERTE";

    private final SessionCaisseRepository sessions;
    private final CaisseRepository caisses;
    private final MouvementCaisseRepository mouvements;
    private final UtilisateurCourant courant;
    private final JdbcTemplate jdbc;
    private final JournalService journal;

    public CaisseSessionService(SessionCaisseRepository sessions, CaisseRepository caisses,
                                MouvementCaisseRepository mouvements, UtilisateurCourant courant,
                                JdbcTemplate jdbc, JournalService journal) {
        this.sessions = sessions;
        this.caisses = caisses;
        this.mouvements = mouvements;
        this.courant = courant;
        this.jdbc = jdbc;
        this.journal = journal;
    }

    private Utilisateur utilisateur() {
        return courant.utilisateur().orElseThrow(() -> new RegleMetierException("Utilisateur connecté introuvable."));
    }

    /** Session ouverte de l'utilisateur connecté. */
    public Optional<SessionCaisse> sessionOuverte() {
        return courant.utilisateur().flatMap(u -> sessions.findFirstByCaissier_IdAndStatutOrderByIdDesc(u.getId(), OUVERTE));
    }

    public List<Caisse> caissesDisponibles() {
        return caisses.disponibles();
    }

    public List<SessionCaisse> historique() {
        return courant.utilisateur().map(u -> sessions.findTop10ByCaissier_IdOrderByIdDesc(u.getId())).orElse(List.of());
    }

    /** Session lisible par l'utilisateur : la sienne, ou toutes pour un administrateur, gérant ou comptable. */
    public Optional<SessionCaisse> sessionVisible(Long id) {
        Optional<SessionCaisse> s = sessions.findById(id);
        if (s.isEmpty() || courant.aUnRole("ADMIN", "GERANT", "COMPTABLE")) {
            return s;
        }
        Long moi = courant.utilisateur().map(Utilisateur::getId).orElse(-1L);
        return s.filter(x -> moi.equals(x.getCaissier().getId()));
    }

    @Transactional
    public SessionCaisse ouvrir(Caisse caisse, BigDecimal fondInitial) {
        Utilisateur u = utilisateur();
        if (sessions.findFirstByCaissier_IdAndStatutOrderByIdDesc(u.getId(), OUVERTE).isPresent()) {
            throw new RegleMetierException("Vous avez déjà une caisse ouverte.");
        }
        if (caisse == null) {
            throw new RegleMetierException("Choisissez la caisse à ouvrir.");
        }
        if (sessions.existsByCaisse_IdAndStatut(caisse.getId(), OUVERTE)) {
            throw new RegleMetierException("La caisse « " + caisse.getNom() + " » est déjà ouverte par un autre caissier.");
        }
        if (fondInitial == null || fondInitial.signum() < 0) {
            throw new RegleMetierException("Le fond de caisse doit être positif ou nul.");
        }
        SessionCaisse s = new SessionCaisse();
        s.setCaisse(caisse);
        s.setCaissier(u);
        s.setFondInitial(fondInitial);
        s.setDateOuverture(LocalDateTime.now());
        s = sessions.saveAndFlush(s);
        journal.journaliser("OUVERTURE_CAISSE", "SessionCaisse", s.getId());
        return s;
    }

    /** Récapitulatif calculé à partir des règlements et des mouvements de la session. */
    public ResumeCaisse resume(SessionCaisse s) {
        ResumeCaisse r = new ResumeCaisse();
        r.setFondInitial(nz(s.getFondInitial()));
        List<Map<String, Object>> enc = jdbc.queryForList(
                "SELECT mp.code, mp.libelle AS mode, count(*) AS nombre, sum(r.montant) AS montant"
                + " FROM pieces_auto.reglement r JOIN pieces_auto.mode_paiement mp ON mp.id = r.mode_paiement_id"
                + " WHERE r.session_caisse_id = ? AND r.statut = 'VALIDE' GROUP BY mp.code, mp.libelle ORDER BY mp.libelle",
                s.getId());
        r.setEncaissements(enc);
        BigDecimal especes = BigDecimal.ZERO;
        BigDecimal autres = BigDecimal.ZERO;
        long nb = 0;
        for (Map<String, Object> e : enc) {
            BigDecimal m = (BigDecimal) e.get("montant");
            nb += ((Number) e.get("nombre")).longValue();
            if ("ESPECES".equals(e.get("code"))) {
                especes = especes.add(m);
            } else {
                autres = autres.add(m);
            }
        }
        r.setEspeces(especes);
        r.setAutresModes(autres);
        r.setNombreReglements(nb);
        List<Map<String, Object>> mvts = jdbc.queryForList(
                "SELECT date_mouvement, type, motif, montant FROM pieces_auto.mouvement_caisse"
                + " WHERE session_caisse_id = ? ORDER BY date_mouvement", s.getId());
        r.setMouvements(mvts);
        for (Map<String, Object> m : mvts) {
            BigDecimal v = (BigDecimal) m.get("montant");
            switch ((String) m.get("type")) {
                case "APPORT" -> r.setApports(r.getApports().add(v));
                case "DEPENSE" -> r.setDepenses(r.getDepenses().add(v));
                case "RETRAIT" -> r.setRetraits(r.getRetraits().add(v));
                case "VERSEMENT_BANQUE" -> r.setVersements(r.getVersements().add(v));
                default -> { }
            }
        }
        return r;
    }

    private SessionCaisse maSessionOuverte(Long sessionId) {
        SessionCaisse s = sessions.findById(sessionId)
                .orElseThrow(() -> new RegleMetierException("Session de caisse introuvable."));
        if (!OUVERTE.equals(s.getStatut())) {
            throw new RegleMetierException("Cette caisse est déjà clôturée.");
        }
        if (!s.getCaissier().getId().equals(utilisateur().getId())) {
            throw new RegleMetierException("Cette caisse a été ouverte par un autre utilisateur.");
        }
        return s;
    }

    /** Dépense, apport, retrait ou versement en banque pendant la session. */
    @Transactional
    public void ajouterMouvement(Long sessionId, String type, BigDecimal montant, String motif) {
        SessionCaisse s = maSessionOuverte(sessionId);
        if (type == null || !TYPES_MOUVEMENT.contains(type)) {
            throw new RegleMetierException("Choisissez le type de mouvement.");
        }
        if (montant == null || montant.signum() <= 0) {
            throw new RegleMetierException("Le montant doit être supérieur à 0.");
        }
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Le motif est obligatoire.");
        }
        if (!"APPORT".equals(type)) {
            BigDecimal disponible = resume(s).getEspecesTheoriques();
            if (montant.compareTo(disponible) > 0) {
                throw new RegleMetierException("Montant supérieur aux espèces en caisse (" + disponible.toPlainString() + " FCFA).");
            }
        }
        MouvementCaisse m = new MouvementCaisse();
        m.setSessionCaisse(s);
        m.setType(type);
        m.setMontant(montant);
        m.setMotif(motif.trim());
        m.setUtilisateur(s.getCaissier());
        m.setDateMouvement(LocalDateTime.now());
        mouvements.saveAndFlush(m);
        journal.journaliser("MOUVEMENT_CAISSE", "SessionCaisse", s.getId());
    }

    /** Clôture : enregistre les espèces théoriques et comptées ; l'écart est calculé par la base. */
    @Transactional
    public SessionCaisse cloturer(Long sessionId, BigDecimal montantCompte) {
        SessionCaisse s = maSessionOuverte(sessionId);
        if (montantCompte == null || montantCompte.signum() < 0) {
            throw new RegleMetierException("Saisissez le montant compté (comptage des billets et pièces).");
        }
        s.setMontantTheorique(resume(s).getEspecesTheoriques());
        s.setMontantCompte(montantCompte);
        s.setDateCloture(LocalDateTime.now());
        s.setStatut("CLOTUREE");
        s = sessions.saveAndFlush(s);
        journal.journaliser("CLOTURE_CAISSE", "SessionCaisse", s.getId());
        return s;
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
