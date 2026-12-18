package ci.globux.pieces.caisse.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/** Sessions de caisse — table <code>session_caisse</code>. */
@Entity
@Table(name = "session_caisse")
@DynamicInsert
public class SessionCaisse extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("OUVERTE", "CLOTUREE");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "caisse_id", nullable = false)
    private Caisse caisse;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "caissier_id", nullable = false)
    private Utilisateur caissier;

    @Column(name = "date_ouverture", nullable = false)
    private LocalDateTime dateOuverture = LocalDateTime.now();

    @Column(name = "fond_initial", nullable = false, precision = 15, scale = 2)
    private BigDecimal fondInitial = BigDecimal.ZERO;

    @Column(name = "date_cloture")
    private LocalDateTime dateCloture;

    @Column(name = "montant_theorique", precision = 15, scale = 2)
    private BigDecimal montantTheorique;

    @Column(name = "montant_compte", precision = 15, scale = 2)
    private BigDecimal montantCompte;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(name = "ecart", precision = 15, scale = 2, insertable = false, updatable = false)
    private BigDecimal ecart;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "OUVERTE";

    public Caisse getCaisse() { return caisse; }
    public void setCaisse(Caisse caisse) { this.caisse = caisse; }

    public Utilisateur getCaissier() { return caissier; }
    public void setCaissier(Utilisateur caissier) { this.caissier = caissier; }

    public LocalDateTime getDateOuverture() { return dateOuverture; }
    public void setDateOuverture(LocalDateTime dateOuverture) { this.dateOuverture = dateOuverture; }

    public BigDecimal getFondInitial() { return fondInitial; }
    public void setFondInitial(BigDecimal fondInitial) { this.fondInitial = fondInitial; }

    public LocalDateTime getDateCloture() { return dateCloture; }
    public void setDateCloture(LocalDateTime dateCloture) { this.dateCloture = dateCloture; }

    public BigDecimal getMontantTheorique() { return montantTheorique; }
    public void setMontantTheorique(BigDecimal montantTheorique) { this.montantTheorique = montantTheorique; }

    public BigDecimal getMontantCompte() { return montantCompte; }
    public void setMontantCompte(BigDecimal montantCompte) { this.montantCompte = montantCompte; }

    public BigDecimal getEcart() { return ecart; }
    public void setEcart(BigDecimal ecart) { this.ecart = ecart; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getLibelleAffichage() {
        return "Session n° " + getId();
    }
}
