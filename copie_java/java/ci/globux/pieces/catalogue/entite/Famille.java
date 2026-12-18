package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Familles de pièces — table <code>famille</code>. */
@Entity
@Table(name = "famille")
@DynamicInsert
public class Famille extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "parent_id")
    private Famille parent;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "taux_marge_cible", precision = 5, scale = 2)
    private BigDecimal tauxMargeCible;

    public Famille getParent() { return parent; }
    public void setParent(Famille parent) { this.parent = parent; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public BigDecimal getTauxMargeCible() { return tauxMargeCible; }
    public void setTauxMargeCible(BigDecimal tauxMargeCible) { this.tauxMargeCible = tauxMargeCible; }

    @Override
    public String getLibelleAffichage() {
        return libelle;
    }
}
