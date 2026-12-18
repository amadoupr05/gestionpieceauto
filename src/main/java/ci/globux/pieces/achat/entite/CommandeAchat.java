package ci.globux.pieces.achat.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.tiers.entite.Fournisseur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Commandes fournisseurs — table <code>commande_achat</code>. */
@Entity
@Table(name = "commande_achat")
@DynamicInsert
public class CommandeAchat extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("BROUILLON", "ENVOYEE", "PARTIELLE", "RECUE", "ANNULEE");

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    @Column(name = "date_commande", nullable = false)
    private LocalDate dateCommande = LocalDate.now();

    @Column(name = "date_prevue")
    private LocalDate datePrevue;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "devise_code", referencedColumnName = "code", nullable = false)
    private Devise devise;

    @Column(name = "taux_change", nullable = false, precision = 15, scale = 6)
    private BigDecimal tauxChange = new BigDecimal("1");

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "dossier_import_id")
    private DossierImport dossierImport;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "BROUILLON";

    @Column(name = "total_devise", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDevise = BigDecimal.ZERO;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Fournisseur getFournisseur() { return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) { this.fournisseur = fournisseur; }

    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }

    public LocalDate getDatePrevue() { return datePrevue; }
    public void setDatePrevue(LocalDate datePrevue) { this.datePrevue = datePrevue; }

    public Devise getDevise() { return devise; }
    public void setDevise(Devise devise) { this.devise = devise; }

    public BigDecimal getTauxChange() { return tauxChange; }
    public void setTauxChange(BigDecimal tauxChange) { this.tauxChange = tauxChange; }

    public DossierImport getDossierImport() { return dossierImport; }
    public void setDossierImport(DossierImport dossierImport) { this.dossierImport = dossierImport; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public BigDecimal getTotalDevise() { return totalDevise; }
    public void setTotalDevise(BigDecimal totalDevise) { this.totalDevise = totalDevise; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
