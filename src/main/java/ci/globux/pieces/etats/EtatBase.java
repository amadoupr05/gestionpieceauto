package ci.globux.pieces.etats;

import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Societe;
import jakarta.annotation.PostConstruct;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Base des états : période (du / au), lignes du résultat, sommes de colonnes, en-tête d'impression. */
public abstract class EtatBase implements Serializable {

    protected final transient EtatService etats;
    private final transient SocieteCourante societeCourante;

    private LocalDate du = LocalDate.now().withDayOfMonth(1);
    private LocalDate au = LocalDate.now();
    private List<Map<String, Object>> lignes = List.of();
    private String raisonSociale;
    private LocalDateTime editeLe;

    protected EtatBase(EtatService etats, SocieteCourante societeCourante) {
        this.etats = etats;
        this.societeCourante = societeCourante;
    }

    @PostConstruct
    public void initialiser() {
        raisonSociale = societeCourante.societe().map(Societe::getRaisonSociale).orElse("");
        actualiser();
    }

    /** Recharge l'état avec les filtres courants. */
    public void actualiser() {
        if (du != null && au != null && du.isAfter(au)) {
            Messages.erreur("La date de début doit précéder la date de fin.");
            return;
        }
        try {
            lignes = charger();
            editeLe = LocalDateTime.now();
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    protected abstract List<Map<String, Object>> charger();

    /** Somme d'une colonne numérique du résultat (pour les lignes de total). */
    public BigDecimal total(String colonne) {
        return total(lignes, colonne);
    }

    public static BigDecimal total(List<Map<String, Object>> lignes, String colonne) {
        BigDecimal t = BigDecimal.ZERO;
        for (Map<String, Object> l : lignes) {
            Object v = l.get(colonne);
            if (v instanceof BigDecimal b) {
                t = t.add(b);
            } else if (v instanceof Number n) {
                t = t.add(BigDecimal.valueOf(n.doubleValue()));
            }
        }
        return t;
    }

    public LocalDate getDu() { return du; }
    public void setDu(LocalDate du) { this.du = du; }
    public LocalDate getAu() { return au; }
    public void setAu(LocalDate au) { this.au = au; }
    public List<Map<String, Object>> getLignes() { return lignes; }
    public String getRaisonSociale() { return raisonSociale; }
    public LocalDateTime getEditeLe() { return editeLe; }
}
