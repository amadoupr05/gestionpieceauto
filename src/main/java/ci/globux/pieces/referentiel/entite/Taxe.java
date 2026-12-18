package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Taxes — table <code>taxe</code>. */
@Entity
@Table(name = "taxe")
@DynamicInsert
public class Taxe extends EntiteBase {
    @Column(name = "code", nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "libelle", nullable = false, length = 60)
    private String libelle;

    @Column(name = "taux", nullable = false, precision = 5, scale = 2)
    private BigDecimal taux;

    @Column(name = "actif", nullable = false)
    private Boolean actif = Boolean.TRUE;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public BigDecimal getTaux() { return taux; }
    public void setTaux(BigDecimal taux) { this.taux = taux; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    @Override
    public String getLibelleAffichage() {
        return libelle + " (" + taux + " %)";
    }
}
