package ci.globux.pieces.audit.service;

import ci.globux.pieces.audit.depot.JournalAuditRepository;
import ci.globux.pieces.audit.entite.JournalAudit;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Journal d'audit. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class JournalAuditService extends CrudService<JournalAudit, Long> {

    public JournalAuditService(JournalAuditRepository repository) {
        super(repository, repository, "id", List.of("action", "entite"));
    }
}
