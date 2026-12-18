package ci.globux.pieces.stock.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Inventaires — table <code>inventaire</code>. */
@Entity
@Table(name = "inventaire")
@DynamicInsert
public class Inventaire extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("COMPLET", "TOURNANT");
    public static final List<String> VALEURS_STATUT = List.of("EN_COURS", "VALIDE", "ANNULE");

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @Column(name = "type", nullable = false, length = 10)
    private String type;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut = LocalDateTime.now();

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "EN_COURS";

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "valide_par")
    private Utilisateur validePar;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }

    public LocalDateTime getDateValidation() { return dateValidation; }
    public void setDateValidation(LocalDateTime dateValidation) { this.dateValidation = dateValidation; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Utilisateur getValidePar() { return validePar; }
    public void setValidePar(Utilisateur validePar) { this.validePar = validePar; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
