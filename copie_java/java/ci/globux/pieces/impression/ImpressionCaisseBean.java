package ci.globux.pieces.impression;

import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.caisse.service.CaisseSessionService;
import ci.globux.pieces.caisse.service.ResumeCaisse;
import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Societe;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/** Ticket de caisse X (session ouverte, provisoire) ou Z (session clôturée) : /impression/caisse.xhtml?id=… */
@Component("impressionCaisseBean")
@RequestScope
public class ImpressionCaisseBean {

    private final CaisseSessionService service;
    private final SocieteCourante societeCourante;

    private SessionCaisse session;
    private ResumeCaisse resume;
    private Societe societe;
    private boolean impressionAuto;
    private final LocalDateTime editeLe = LocalDateTime.now();

    public ImpressionCaisseBean(CaisseSessionService service, SocieteCourante societeCourante) {
        this.service = service;
        this.societeCourante = societeCourante;
    }

    @PostConstruct
    public void charger() {
        Map<String, String> p = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        societe = societeCourante.societe().orElse(null);
        impressionAuto = "1".equals(p.get("auto"));
        String id = p.get("id");
        if (id != null && id.matches("\\d{1,18}")) {
            service.sessionVisible(Long.valueOf(id)).ifPresent(s -> {
                session = s;
                resume = service.resume(s);
            });
        }
    }

    public boolean isCloturee() {
        return session != null && "CLOTUREE".equals(session.getStatut());
    }

    /** Écart de la clôture (compté − théorique), ou null si la caisse n'est pas clôturée. */
    public BigDecimal getEcart() {
        return isCloturee() && session.getMontantCompte() != null && session.getMontantTheorique() != null
                ? session.getMontantCompte().subtract(session.getMontantTheorique()) : null;
    }

    public SessionCaisse getSession() { return session; }
    public ResumeCaisse getResume() { return resume; }
    public Societe getSociete() { return societe; }
    public boolean isImpressionAuto() { return impressionAuto; }
    public LocalDateTime getEditeLe() { return editeLe; }
}
