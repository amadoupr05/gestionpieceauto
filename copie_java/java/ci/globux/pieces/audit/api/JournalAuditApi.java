package ci.globux.pieces.audit.api;

import ci.globux.pieces.audit.entite.JournalAudit;
import ci.globux.pieces.audit.service.JournalAuditService;
import ci.globux.pieces.commun.LectureApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Journal d'audit (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/journal-audit")
public class JournalAuditApi extends LectureApi<JournalAudit, Long> {

    public JournalAuditApi(JournalAuditService service) {
        super(service);
    }
}
