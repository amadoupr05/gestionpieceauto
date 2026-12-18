package ci.globux.pieces.stock.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Mouvements de stock — table <code>mouvement_stock</code>. */
@Entity
@Table(name = "mouvement_stock")
@DynamicInsert
public class MouvementStock extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("ENTREE_ACHAT", "SORTIE_VENTE", "RETOUR_CLIENT", "RETOUR_FOURNISSEUR", "TRANSFERT", "AJUSTEMENT", "INVENTAIRE", "REBUT");

    @Column(name = "date_mouvement", nullable = false)
    private LocalDateTime dateMouvement = LocalDateTime.now();

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @Column(name = "cout_unitaire", nullable = false, precision = 15, scale = 2)
    private BigDecimal coutUnitaire = BigDecimal.ZERO;

    @Column(name = "document_type", length = 30)
    private String documentType;

    @Column(name = "document_id")
    private Long documentId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "motif", length = 255)
    private String motif;

    public LocalDateTime getDateMouvement() { return dateMouvement; }
    public void setDateMouvement(LocalDateTime dateMouvement) { this.dateMouvement = dateMouvement; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public Emplacement getEmplacement() { return emplacement; }
    public void setEmplacement(Emplacement emplacement) { this.emplacement = emplacement; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public BigDecimal getCoutUnitaire() { return coutUnitaire; }
    public void setCoutUnitaire(BigDecimal coutUnitaire) { this.coutUnitaire = coutUnitaire; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    @Override
    public String getLibelleAffichage() {
        return type + " n° " + getId();
    }
}
