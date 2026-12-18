package ci.globux.pieces.vente.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.entite.VehiculeClient;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.DynamicInsert;

/** Devis, commandes et factures — table <code>document_vente</code>. */
@Entity
@Table(name = "document_vente")
@DynamicInsert
public class DocumentVente extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("DEVIS", "COMMANDE", "BON_LIVRAISON", "FACTURE", "AVOIR", "TICKET");
    public static final List<String> VALEURS_STATUT = List.of("BROUILLON", "VALIDE", "PAYE", "PARTIEL", "ANNULE");
    public static final List<String> VALEURS_FNE_STATUT = List.of("NON_ENVOYE", "CERTIFIE", "ERREUR");

    @Column(name = "type", nullable = false, length = 15)
    private String type;

    @Column(name = "numero", nullable = false, length = 25)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "magasin_id", nullable = false)
    private Magasin magasin;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "vehicule_client_id")
    private VehiculeClient vehiculeClient;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vendeur_id", nullable = false)
    private Utilisateur vendeur;

    @Column(name = "date_document", nullable = false)
    private LocalDateTime dateDocument = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "document_origine_id")
    private DocumentVente documentOrigine;

    @Column(name = "total_ht", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(name = "total_remise", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalRemise = BigDecimal.ZERO;

    @Column(name = "total_tva", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(name = "total_ttc", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalTtc = BigDecimal.ZERO;

    @Column(name = "montant_regle", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantRegle = BigDecimal.ZERO;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "BROUILLON";

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "fne_numero", length = 60)
    private String fneNumero;

    @Column(name = "fne_qr_code", columnDefinition = "text")
    private String fneQrCode;

    @Column(name = "fne_statut", length = 12)
    private String fneStatut;

    @Column(name = "uuid_hors_ligne", unique = true)
    private UUID uuidHorsLigne;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Magasin getMagasin() { return magasin; }
    public void setMagasin(Magasin magasin) { this.magasin = magasin; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public VehiculeClient getVehiculeClient() { return vehiculeClient; }
    public void setVehiculeClient(VehiculeClient vehiculeClient) { this.vehiculeClient = vehiculeClient; }

    public Utilisateur getVendeur() { return vendeur; }
    public void setVendeur(Utilisateur vendeur) { this.vendeur = vendeur; }

    public LocalDateTime getDateDocument() { return dateDocument; }
    public void setDateDocument(LocalDateTime dateDocument) { this.dateDocument = dateDocument; }

    public DocumentVente getDocumentOrigine() { return documentOrigine; }
    public void setDocumentOrigine(DocumentVente documentOrigine) { this.documentOrigine = documentOrigine; }

    public BigDecimal getTotalHt() { return totalHt; }
    public void setTotalHt(BigDecimal totalHt) { this.totalHt = totalHt; }

    public BigDecimal getTotalRemise() { return totalRemise; }
    public void setTotalRemise(BigDecimal totalRemise) { this.totalRemise = totalRemise; }

    public BigDecimal getTotalTva() { return totalTva; }
    public void setTotalTva(BigDecimal totalTva) { this.totalTva = totalTva; }

    public BigDecimal getTotalTtc() { return totalTtc; }
    public void setTotalTtc(BigDecimal totalTtc) { this.totalTtc = totalTtc; }

    public BigDecimal getMontantRegle() { return montantRegle; }
    public void setMontantRegle(BigDecimal montantRegle) { this.montantRegle = montantRegle; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDate getDateEcheance() { return dateEcheance; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }

    public String getFneNumero() { return fneNumero; }
    public void setFneNumero(String fneNumero) { this.fneNumero = fneNumero; }

    public String getFneQrCode() { return fneQrCode; }
    public void setFneQrCode(String fneQrCode) { this.fneQrCode = fneQrCode; }

    public String getFneStatut() { return fneStatut; }
    public void setFneStatut(String fneStatut) { this.fneStatut = fneStatut; }

    public UUID getUuidHorsLigne() { return uuidHorsLigne; }
    public void setUuidHorsLigne(UUID uuidHorsLigne) { this.uuidHorsLigne = uuidHorsLigne; }

    @Override
    public String getLibelleAffichage() {
        return type + " " + numero;
    }
}
