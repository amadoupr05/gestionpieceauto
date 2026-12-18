package ci.globux.pieces.stock.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Lignes de transferts — table <code>ligne_transfert</code>. */
@Entity
@Table(name = "ligne_transfert")
@DynamicInsert
public class LigneTransfert extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "transfert_id", nullable = false)
    private Transfert transfert;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "quantite_envoyee", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantiteEnvoyee;

    @Column(name = "quantite_recue", precision = 12, scale = 3)
    private BigDecimal quantiteRecue;

    public Transfert getTransfert() { return transfert; }
    public void setTransfert(Transfert transfert) { this.transfert = transfert; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public BigDecimal getQuantiteEnvoyee() { return quantiteEnvoyee; }
    public void setQuantiteEnvoyee(BigDecimal quantiteEnvoyee) { this.quantiteEnvoyee = quantiteEnvoyee; }

    public BigDecimal getQuantiteRecue() { return quantiteRecue; }
    public void setQuantiteRecue(BigDecimal quantiteRecue) { this.quantiteRecue = quantiteRecue; }

    @Override
    public String getLibelleAffichage() {
        return "Ligne n° " + getId();
    }
}
