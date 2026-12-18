package ci.globux.pieces.caisse.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Modes de paiement — table <code>mode_paiement</code>. */
@Entity
@Table(name = "mode_paiement")
@DynamicInsert
public class ModePaiement extends EntiteBase {
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "libelle", nullable = false, length = 60)
    private String libelle;

    @Column(name = "frais_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal fraisPct = BigDecimal.ZERO;

    @Column(name = "actif", nullable = false)
    private Boolean actif = Boolean.TRUE;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public BigDecimal getFraisPct() { return fraisPct; }
    public void setFraisPct(BigDecimal fraisPct) { this.fraisPct = fraisPct; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    @Override
    public String getLibelleAffichage() {
        return libelle;
    }
}
