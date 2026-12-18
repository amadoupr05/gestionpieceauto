package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

/** Compatibilités pièces / véhicules — table <code>compatibilite</code>. */
@Entity
@Table(name = "compatibilite")
@DynamicInsert
public class Compatibilite extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "modele_vehicule_id", nullable = false)
    private ModeleVehicule modeleVehicule;

    @Column(name = "position", length = 30)
    private String position;

    @Column(name = "remarque", length = 255)
    private String remarque;

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public ModeleVehicule getModeleVehicule() { return modeleVehicule; }
    public void setModeleVehicule(ModeleVehicule modeleVehicule) { this.modeleVehicule = modeleVehicule; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getRemarque() { return remarque; }
    public void setRemarque(String remarque) { this.remarque = remarque; }

    @Override
    public String getLibelleAffichage() {
        return "Compatibilité n° " + getId();
    }
}
