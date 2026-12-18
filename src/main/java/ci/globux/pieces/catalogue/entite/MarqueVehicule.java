package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

/** Marques de véhicules — table <code>marque_vehicule</code>. */
@Entity
@Table(name = "marque_vehicule")
@DynamicInsert
public class MarqueVehicule extends EntiteBase {
    @Column(name = "nom", nullable = false, unique = true, length = 60)
    private String nom;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    @Override
    public String getLibelleAffichage() {
        return nom;
    }
}
