package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.DynamicInsert;

/** Prix des articles — table <code>prix_article</code>. */
@Entity
@Table(name = "prix_article")
@DynamicInsert
public class PrixArticle extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categorie_prix_id", nullable = false)
    private CategoriePrix categoriePrix;

    @Column(name = "prix_ht", nullable = false, precision = 15, scale = 2)
    private BigDecimal prixHt;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut = LocalDate.now();

    @Column(name = "date_fin")
    private LocalDate dateFin;

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public CategoriePrix getCategoriePrix() { return categoriePrix; }
    public void setCategoriePrix(CategoriePrix categoriePrix) { this.categoriePrix = categoriePrix; }

    public BigDecimal getPrixHt() { return prixHt; }
    public void setPrixHt(BigDecimal prixHt) { this.prixHt = prixHt; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    @Override
    public String getLibelleAffichage() {
        return "Prix n° " + getId();
    }
}
