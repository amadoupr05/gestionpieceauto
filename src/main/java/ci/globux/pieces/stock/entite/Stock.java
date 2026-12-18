package ci.globux.pieces.stock.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Stocks — table <code>stock</code>. */
@Entity
@Table(name = "stock")
@DynamicInsert
public class Stock extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 3, updatable = false)
    private BigDecimal quantite = BigDecimal.ZERO;

    @Column(name = "quantite_reservee", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantiteReservee = BigDecimal.ZERO;

    @Column(name = "stock_min", precision = 12, scale = 3)
    private BigDecimal stockMin;

    @Column(name = "stock_max", precision = 12, scale = 3)
    private BigDecimal stockMax;

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public Emplacement getEmplacement() { return emplacement; }
    public void setEmplacement(Emplacement emplacement) { this.emplacement = emplacement; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public BigDecimal getQuantiteReservee() { return quantiteReservee; }
    public void setQuantiteReservee(BigDecimal quantiteReservee) { this.quantiteReservee = quantiteReservee; }

    public BigDecimal getStockMin() { return stockMin; }
    public void setStockMin(BigDecimal stockMin) { this.stockMin = stockMin; }

    public BigDecimal getStockMax() { return stockMax; }
    public void setStockMax(BigDecimal stockMax) { this.stockMax = stockMax; }

    @Override
    public String getLibelleAffichage() {
        return "Stock n° " + getId();
    }
}
