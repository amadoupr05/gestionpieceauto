package ci.globux.pieces.stock.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/** Lignes d'inventaires — table <code>ligne_inventaire</code>. */
@Entity
@Table(name = "ligne_inventaire")
@DynamicInsert
public class LigneInventaire extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "inventaire_id", nullable = false)
    private Inventaire inventaire;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @Column(name = "quantite_theorique", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantiteTheorique;

    @Column(name = "quantite_comptee", precision = 12, scale = 3)
    private BigDecimal quantiteComptee;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(name = "ecart", precision = 12, scale = 3, insertable = false, updatable = false)
    private BigDecimal ecart;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "compte_par")
    private Utilisateur comptePar;

    public Inventaire getInventaire() { return inventaire; }
    public void setInventaire(Inventaire inventaire) { this.inventaire = inventaire; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public Emplacement getEmplacement() { return emplacement; }
    public void setEmplacement(Emplacement emplacement) { this.emplacement = emplacement; }

    public BigDecimal getQuantiteTheorique() { return quantiteTheorique; }
    public void setQuantiteTheorique(BigDecimal quantiteTheorique) { this.quantiteTheorique = quantiteTheorique; }

    public BigDecimal getQuantiteComptee() { return quantiteComptee; }
    public void setQuantiteComptee(BigDecimal quantiteComptee) { this.quantiteComptee = quantiteComptee; }

    public BigDecimal getEcart() { return ecart; }
    public void setEcart(BigDecimal ecart) { this.ecart = ecart; }

    public Utilisateur getComptePar() { return comptePar; }
    public void setComptePar(Utilisateur comptePar) { this.comptePar = comptePar; }

    @Override
    public String getLibelleAffichage() {
        return "Ligne n° " + getId();
    }
}
