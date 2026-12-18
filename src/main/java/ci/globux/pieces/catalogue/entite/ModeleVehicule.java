package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Modèles de véhicules — table <code>modele_vehicule</code>. */
@Entity
@Table(name = "modele_vehicule")
@DynamicInsert
public class ModeleVehicule extends EntiteBase {
    public static final List<String> VALEURS_CARBURANT = List.of("ESSENCE", "DIESEL", "HYBRIDE", "ELECTRIQUE", "GPL");
    public static final List<String> VALEURS_TYPE = List.of("VL", "4X4", "UTILITAIRE", "POIDS_LOURD", "MOTO");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "marque_vehicule_id", nullable = false)
    private MarqueVehicule marqueVehicule;

    @Column(name = "modele", nullable = false, length = 80)
    private String modele;

    @Column(name = "version_vehicule", length = 80)
    private String versionVehicule;

    @Column(name = "code_moteur", length = 30)
    private String codeMoteur;

    @Column(name = "carburant", length = 12)
    private String carburant;

    @Column(name = "annee_debut")
    private Short anneeDebut;

    @Column(name = "annee_fin")
    private Short anneeFin;

    @Column(name = "type", nullable = false, length = 12)
    private String type = "VL";

    public MarqueVehicule getMarqueVehicule() { return marqueVehicule; }
    public void setMarqueVehicule(MarqueVehicule marqueVehicule) { this.marqueVehicule = marqueVehicule; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public String getVersionVehicule() { return versionVehicule; }
    public void setVersionVehicule(String versionVehicule) { this.versionVehicule = versionVehicule; }

    public String getCodeMoteur() { return codeMoteur; }
    public void setCodeMoteur(String codeMoteur) { this.codeMoteur = codeMoteur; }

    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }

    public Short getAnneeDebut() { return anneeDebut; }
    public void setAnneeDebut(Short anneeDebut) { this.anneeDebut = anneeDebut; }

    public Short getAnneeFin() { return anneeFin; }
    public void setAnneeFin(Short anneeFin) { this.anneeFin = anneeFin; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String getLibelleAffichage() {
        return modele + (versionVehicule != null ? " " + versionVehicule : "");
    }
}
