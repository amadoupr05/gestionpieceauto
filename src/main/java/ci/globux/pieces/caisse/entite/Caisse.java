package ci.globux.pieces.caisse.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Magasin;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

/** Caisses — table <code>caisse</code>. */
@Entity
@Table(name = "caisse")
@DynamicInsert
public class Caisse extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "magasin_id", nullable = false)
    private Magasin magasin;

    @Column(name = "nom", nullable = false, length = 50)
    private String nom;

    @Column(name = "actif", nullable = false)
    private Boolean actif = Boolean.TRUE;

    public Magasin getMagasin() { return magasin; }
    public void setMagasin(Magasin magasin) { this.magasin = magasin; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    @Override
    public String getLibelleAffichage() {
        return nom;
    }
}
