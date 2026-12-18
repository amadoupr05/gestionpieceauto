package ci.globux.pieces.vente.entite;

import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.tiers.entite.Client;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Règlements clients — table <code>reglement</code>. */
@Entity
@Table(name = "reglement")
@DynamicInsert
public class Reglement extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("VALIDE", "EN_ATTENTE", "ANNULE");

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mode_paiement_id", nullable = false)
    private ModePaiement modePaiement;

    @Column(name = "montant", nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_reglement", nullable = false)
    private LocalDateTime dateReglement = LocalDateTime.now();

    @Column(name = "reference_transaction", length = 60)
    private String referenceTransaction;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "session_caisse_id")
    private SessionCaisse sessionCaisse;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "VALIDE";

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public ModePaiement getModePaiement() { return modePaiement; }
    public void setModePaiement(ModePaiement modePaiement) { this.modePaiement = modePaiement; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public LocalDateTime getDateReglement() { return dateReglement; }
    public void setDateReglement(LocalDateTime dateReglement) { this.dateReglement = dateReglement; }

    public String getReferenceTransaction() { return referenceTransaction; }
    public void setReferenceTransaction(String referenceTransaction) { this.referenceTransaction = referenceTransaction; }

    public SessionCaisse getSessionCaisse() { return sessionCaisse; }
    public void setSessionCaisse(SessionCaisse sessionCaisse) { this.sessionCaisse = sessionCaisse; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
