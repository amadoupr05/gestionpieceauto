package ci.globux.pieces.achat.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Lignes de commandes fournisseurs — table <code>ligne_commande_achat</code>. */
@Entity
@Table(name = "ligne_commande_achat")
@DynamicInsert
public class LigneCommandeAchat extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "commande_achat_id", nullable = false)
    private CommandeAchat commandeAchat;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire_devise", nullable = false, precision = 15, scale = 4)
    private BigDecimal prixUnitaireDevise;

    @Column(name = "quantite_recue", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantiteRecue = BigDecimal.ZERO;

    public CommandeAchat getCommandeAchat() { return commandeAchat; }
    public void setCommandeAchat(CommandeAchat commandeAchat) { this.commandeAchat = commandeAchat; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public BigDecimal getPrixUnitaireDevise() { return prixUnitaireDevise; }
    public void setPrixUnitaireDevise(BigDecimal prixUnitaireDevise) { this.prixUnitaireDevise = prixUnitaireDevise; }

    public BigDecimal getQuantiteRecue() { return quantiteRecue; }
    public void setQuantiteRecue(BigDecimal quantiteRecue) { this.quantiteRecue = quantiteRecue; }

    @Override
    public String getLibelleAffichage() {
        return "Ligne n° " + getId();
    }
}
