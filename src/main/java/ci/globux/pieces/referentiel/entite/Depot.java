package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Dépôts — table <code>depot</code>. */
@Entity
@Table(name = "depot")
@DynamicInsert
public class Depot extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("VENTE", "RESERVE", "TRANSIT", "REBUT");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "magasin_id", nullable = false)
    private Magasin magasin;

    @Column(name = "code", nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "type", nullable = false, length = 10)
    private String type;

    @Column(name = "actif", nullable = false)
    private Boolean actif = Boolean.TRUE;

    public Magasin getMagasin() { return magasin; }
    public void setMagasin(Magasin magasin) { this.magasin = magasin; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    @Override
    public String getLibelleAffichage() {
        return code + " — " + nom;
    }
}
