package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/** Références (OEM / équivalences) — table <code>reference_article</code>. */
@Entity
@Table(name = "reference_article")
@DynamicInsert
public class ReferenceArticle extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("OEM", "EQUIVALENTE", "FOURNISSEUR");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "type", nullable = false, length = 12)
    private String type;

    @Column(name = "reference", nullable = false, length = 50)
    private String reference;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(name = "reference_normalisee", length = 50, insertable = false, updatable = false)
    private String referenceNormalisee;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "marque_piece_id")
    private MarquePiece marquePiece;

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getReferenceNormalisee() { return referenceNormalisee; }
    public void setReferenceNormalisee(String referenceNormalisee) { this.referenceNormalisee = referenceNormalisee; }

    public MarquePiece getMarquePiece() { return marquePiece; }
    public void setMarquePiece(MarquePiece marquePiece) { this.marquePiece = marquePiece; }

    @Override
    public String getLibelleAffichage() {
        return reference;
    }
}
