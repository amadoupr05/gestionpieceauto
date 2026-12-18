package ci.globux.pieces.achat.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.tiers.entite.Fournisseur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Factures fournisseurs — table <code>facture_fournisseur</code>. */
@Entity
@Table(name = "facture_fournisseur")
@DynamicInsert
public class FactureFournisseur extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("A_PAYER", "PARTIELLE", "PAYEE");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    @Column(name = "numero_fournisseur", nullable = false, length = 40)
    private String numeroFournisseur;

    @Column(name = "date_facture", nullable = false)
    private LocalDate dateFacture;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "montant_devise", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantDevise;

    @Column(name = "montant_xof", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantXof;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "A_PAYER";

    public Fournisseur getFournisseur() { return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) { this.fournisseur = fournisseur; }

    public String getNumeroFournisseur() { return numeroFournisseur; }
    public void setNumeroFournisseur(String numeroFournisseur) { this.numeroFournisseur = numeroFournisseur; }

    public LocalDate getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDate dateFacture) { this.dateFacture = dateFacture; }

    public LocalDate getDateEcheance() { return dateEcheance; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }

    public BigDecimal getMontantDevise() { return montantDevise; }
    public void setMontantDevise(BigDecimal montantDevise) { this.montantDevise = montantDevise; }

    public BigDecimal getMontantXof() { return montantXof; }
    public void setMontantXof(BigDecimal montantXof) { this.montantXof = montantXof; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getLibelleAffichage() {
        return numeroFournisseur;
    }
}
