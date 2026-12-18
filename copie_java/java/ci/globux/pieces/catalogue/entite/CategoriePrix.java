package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Catégories de prix — table <code>categorie_prix</code>. */
@Entity
@Table(name = "categorie_prix")
@DynamicInsert
public class CategoriePrix extends EntiteBase {
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "libelle", nullable = false, length = 60)
    private String libelle;

    @Column(name = "coefficient_defaut", precision = 6, scale = 3)
    private BigDecimal coefficientDefaut;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public BigDecimal getCoefficientDefaut() { return coefficientDefaut; }
    public void setCoefficientDefaut(BigDecimal coefficientDefaut) { this.coefficientDefaut = coefficientDefaut; }

    @Override
    public String getLibelleAffichage() {
        return libelle;
    }
}
