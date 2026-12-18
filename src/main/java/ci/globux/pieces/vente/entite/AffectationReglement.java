package ci.globux.pieces.vente.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Affectations des règlements — table <code>affectation_reglement</code>. */
@Entity
@Table(name = "affectation_reglement")
@DynamicInsert
public class AffectationReglement extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reglement_id", nullable = false)
    private Reglement reglement;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "document_vente_id", nullable = false)
    private DocumentVente documentVente;

    @Column(name = "montant", nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    public Reglement getReglement() { return reglement; }
    public void setReglement(Reglement reglement) { this.reglement = reglement; }

    public DocumentVente getDocumentVente() { return documentVente; }
    public void setDocumentVente(DocumentVente documentVente) { this.documentVente = documentVente; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    @Override
    public String getLibelleAffichage() {
        return "Affectation n° " + getId();
    }
}
