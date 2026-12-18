package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Marques de pièces — table <code>marque_piece</code>. */
@Entity
@Table(name = "marque_piece")
@DynamicInsert
public class MarquePiece extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("ORIGINE", "EQUIPEMENTIER", "ADAPTABLE");

    @Column(name = "nom", nullable = false, unique = true, length = 80)
    private String nom;

    @Column(name = "pays", length = 40)
    private String pays;

    @Column(name = "type", nullable = false, length = 15)
    private String type;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String getLibelleAffichage() {
        return nom;
    }
}
