package ci.globux.pieces.tiers.entite;

import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

/** Véhicules des clients — table <code>vehicule_client</code>. */
@Entity
@Table(name = "vehicule_client")
@DynamicInsert
public class VehiculeClient extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "modele_vehicule_id")
    private ModeleVehicule modeleVehicule;

    @Column(name = "immatriculation", length = 20)
    private String immatriculation;

    @Column(name = "vin", length = 17)
    private String vin;

    @Column(name = "annee")
    private Short annee;

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public ModeleVehicule getModeleVehicule() { return modeleVehicule; }
    public void setModeleVehicule(ModeleVehicule modeleVehicule) { this.modeleVehicule = modeleVehicule; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }

    public Short getAnnee() { return annee; }
    public void setAnnee(Short annee) { this.annee = annee; }

    @Override
    public String getLibelleAffichage() {
        return immatriculation;
    }
}
