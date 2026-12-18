package ci.globux.pieces.vente.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Taxe;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/** Lignes des documents de vente — table <code>ligne_document_vente</code>. */
@Entity
@Table(name = "ligne_document_vente")
@DynamicInsert
public class LigneDocumentVente extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "document_vente_id", nullable = false)
    private DocumentVente documentVente;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "designation", nullable = false, length = 200)
    private String designation;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire_ht", nullable = false, precision = 15, scale = 2)
    private BigDecimal prixUnitaireHt;

    @Column(name = "remise_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal remisePct = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "taxe_id")
    private Taxe taxe;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(name = "montant_ht", precision = 15, scale = 2, insertable = false, updatable = false)
    private BigDecimal montantHt;

    @Column(name = "cout_unitaire", nullable = false, precision = 15, scale = 2)
    private BigDecimal coutUnitaire = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "remise_validee_par")
    private Utilisateur remiseValideePar;

    public DocumentVente getDocumentVente() { return documentVente; }
    public void setDocumentVente(DocumentVente documentVente) { this.documentVente = documentVente; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }

    public BigDecimal getRemisePct() { return remisePct; }
    public void setRemisePct(BigDecimal remisePct) { this.remisePct = remisePct; }

    public Taxe getTaxe() { return taxe; }
    public void setTaxe(Taxe taxe) { this.taxe = taxe; }

    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }

    public BigDecimal getCoutUnitaire() { return coutUnitaire; }
    public void setCoutUnitaire(BigDecimal coutUnitaire) { this.coutUnitaire = coutUnitaire; }

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public Utilisateur getRemiseValideePar() { return remiseValideePar; }
    public void setRemiseValideePar(Utilisateur remiseValideePar) { this.remiseValideePar = remiseValideePar; }

    @Override
    public String getLibelleAffichage() {
        return designation;
    }
}
