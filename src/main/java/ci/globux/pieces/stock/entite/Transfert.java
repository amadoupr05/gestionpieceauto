package ci.globux.pieces.stock.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Transferts entre dépôts — table <code>transfert</code>. */
@Entity
@Table(name = "transfert")
@DynamicInsert
public class Transfert extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("BROUILLON", "EXPEDIE", "RECU", "ANNULE");

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_source_id", nullable = false)
    private Depot depotSource;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_destination_id", nullable = false)
    private Depot depotDestination;

    @Column(name = "date_envoi")
    private LocalDateTime dateEnvoi;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "BROUILLON";

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Depot getDepotSource() { return depotSource; }
    public void setDepotSource(Depot depotSource) { this.depotSource = depotSource; }

    public Depot getDepotDestination() { return depotDestination; }
    public void setDepotDestination(Depot depotDestination) { this.depotDestination = depotDestination; }

    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(LocalDateTime dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public LocalDateTime getDateReception() { return dateReception; }
    public void setDateReception(LocalDateTime dateReception) { this.dateReception = dateReception; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
