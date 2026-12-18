package ci.globux.pieces.achat.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Emplacement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/** Lignes de réceptions — table <code>ligne_reception</code>. */
@Entity
@Table(name = "ligne_reception")
@DynamicInsert
public class LigneReception extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reception_id", nullable = false)
    private Reception reception;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ligne_commande_id", nullable = false)
    private LigneCommandeAchat ligneCommande;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @Column(name = "prix_achat_xof", nullable = false, precision = 15, scale = 2)
    private BigDecimal prixAchatXof;

    @Column(name = "frais_approche_unitaire", nullable = false, precision = 15, scale = 2)
    private BigDecimal fraisApprocheUnitaire = BigDecimal.ZERO;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(name = "cout_revient_unitaire", precision = 15, scale = 2, insertable = false, updatable = false)
    private BigDecimal coutRevientUnitaire;

    public Reception getReception() { return reception; }
    public void setReception(Reception reception) { this.reception = reception; }

    public LigneCommandeAchat getLigneCommande() { return ligneCommande; }
    public void setLigneCommande(LigneCommandeAchat ligneCommande) { this.ligneCommande = ligneCommande; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public Emplacement getEmplacement() { return emplacement; }
    public void setEmplacement(Emplacement emplacement) { this.emplacement = emplacement; }

    public BigDecimal getPrixAchatXof() { return prixAchatXof; }
    public void setPrixAchatXof(BigDecimal prixAchatXof) { this.prixAchatXof = prixAchatXof; }

    public BigDecimal getFraisApprocheUnitaire() { return fraisApprocheUnitaire; }
    public void setFraisApprocheUnitaire(BigDecimal fraisApprocheUnitaire) { this.fraisApprocheUnitaire = fraisApprocheUnitaire; }

    public BigDecimal getCoutRevientUnitaire() { return coutRevientUnitaire; }
    public void setCoutRevientUnitaire(BigDecimal coutRevientUnitaire) { this.coutRevientUnitaire = coutRevientUnitaire; }

    @Override
    public String getLibelleAffichage() {
        return "Ligne n° " + getId();
    }
}
