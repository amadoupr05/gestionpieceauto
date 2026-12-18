package ci.globux.pieces.caisse.web;

import ci.globux.pieces.caisse.entite.Caisse;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.caisse.service.CaisseSessionService;
import ci.globux.pieces.caisse.service.ResumeCaisse;
import ci.globux.pieces.commun.Messages;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Page /caisse/ma_caisse.xhtml : ouverture, suivi en direct, mouvements, comptage et clôture de la caisse. */
@Component("maCaisseBean")
@ViewScoped
public class MaCaisseBean implements Serializable {

    private final transient CaisseSessionService service;

    private SessionCaisse session;
    private ResumeCaisse resume;
    private List<Caisse> caissesDisponibles = List.of();
    private Caisse caisse;
    private BigDecimal fondInitial = BigDecimal.ZERO;
    private String typeMouvement = "DEPENSE";
    private BigDecimal montantMouvement;
    private String motifMouvement;
    private List<Coupure> coupures;
    private SessionCaisse derniereCloture;

    public MaCaisseBean(CaisseSessionService service) {
        this.service = service;
    }

    @PostConstruct
    public void charger() {
        session = service.sessionOuverte().orElse(null);
        resume = session == null ? null : service.resume(session);
        caissesDisponibles = session == null ? service.caissesDisponibles() : List.of();
        if (caisse == null && caissesDisponibles.size() == 1) {
            caisse = caissesDisponibles.get(0);
        }
        if (coupures == null) {
            coupures = nouveauComptage();
        }
    }

    private static List<Coupure> nouveauComptage() {
        List<Coupure> c = new ArrayList<>();
        for (int v : new int[]{10000, 5000, 2000, 1000, 500}) {
            c.add(new Coupure(v, "Billet"));
        }
        for (int v : new int[]{500, 250, 200, 100, 50, 25, 10, 5}) {
            c.add(new Coupure(v, "Pièce"));
        }
        return c;
    }

    public void ouvrir() {
        try {
            service.ouvrir(caisse, fondInitial);
            Messages.info("Caisse ouverte. Bonne journée !");
            derniereCloture = null;
            charger();
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void ajouterMouvement() {
        try {
            service.ajouterMouvement(session.getId(), typeMouvement, montantMouvement, motifMouvement);
            Messages.info("Mouvement enregistré.");
            montantMouvement = null;
            motifMouvement = null;
            charger();
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void cloturer() {
        try {
            derniereCloture = service.cloturer(session.getId(), getMontantCompte());
            BigDecimal ecart = derniereCloture.getMontantCompte().subtract(derniereCloture.getMontantTheorique());
            Messages.info("Caisse clôturée. Écart : " + ecart.toPlainString() + " FCFA. Imprimez le ticket Z.");
            coupures = nouveauComptage();
            charger();
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public BigDecimal getMontantCompte() {
        return coupures.stream().map(Coupure::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getEcart() {
        return resume == null ? BigDecimal.ZERO : getMontantCompte().subtract(resume.getEspecesTheoriques());
    }

    public List<SessionCaisse> getHistorique() { return service.historique(); }
    public List<String> getTypesMouvement() { return CaisseSessionService.TYPES_MOUVEMENT; }

    public SessionCaisse getSession() { return session; }
    public ResumeCaisse getResume() { return resume; }
    public List<Caisse> getCaissesDisponibles() { return caissesDisponibles; }
    public Caisse getCaisse() { return caisse; }
    public void setCaisse(Caisse caisse) { this.caisse = caisse; }
    public BigDecimal getFondInitial() { return fondInitial; }
    public void setFondInitial(BigDecimal fondInitial) { this.fondInitial = fondInitial; }
    public String getTypeMouvement() { return typeMouvement; }
    public void setTypeMouvement(String typeMouvement) { this.typeMouvement = typeMouvement; }
    public BigDecimal getMontantMouvement() { return montantMouvement; }
    public void setMontantMouvement(BigDecimal montantMouvement) { this.montantMouvement = montantMouvement; }
    public String getMotifMouvement() { return motifMouvement; }
    public void setMotifMouvement(String motifMouvement) { this.motifMouvement = motifMouvement; }
    public List<Coupure> getCoupures() { return coupures; }
    public SessionCaisse getDerniereCloture() { return derniereCloture; }
}
