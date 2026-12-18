package ci.globux.pieces.audit.web;

import ci.globux.pieces.audit.entite.JournalAudit;
import ci.globux.pieces.audit.service.JournalAuditService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Journal d'audit — page /audit/journal_audit.xhtml */
@Component("journalAuditBean")
@ViewScoped
public class JournalAuditBean extends CrudBean<JournalAudit, Long> {

    private final transient JournalAuditService journalAuditService;
    private final transient UtilisateurService utilisateurService;

    public JournalAuditBean(JournalAuditService journalAuditService, UtilisateurService utilisateurService) {
        super(journalAuditService);
        this.journalAuditService = journalAuditService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected JournalAudit creer() { return new JournalAudit(); }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    @Override
    public boolean isCreable() { return false; }

    @Override
    public boolean isModifiable() { return false; }

    @Override
    public boolean isSupprimable() { return false; }
}
