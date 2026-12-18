package ci.globux.pieces.commun;

import ci.globux.pieces.securite.AuditeurConnecte;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Écrit dans journal_audit les créations, modifications et suppressions faites par les utilisateurs. */
@Service
public class JournalService {

    private final JdbcTemplate jdbc;
    private final AuditeurConnecte auditeur;

    public JournalService(JdbcTemplate jdbc, AuditeurConnecte auditeur) {
        this.jdbc = jdbc;
        this.auditeur = auditeur;
    }

    public void journaliser(String action, String entite, Object entiteId) {
        auditeur.getCurrentAuditor().ifPresent(utilisateurId -> jdbc.update(
                "INSERT INTO pieces_auto.journal_audit (utilisateur_id, action, entite, entite_id) VALUES (?, ?, ?, ?)",
                utilisateurId, action, entite, entiteId instanceof Number n ? n.longValue() : null));
    }
}
