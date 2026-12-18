package ci.globux.pieces.achat.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Dossiers d'importation — table <code>dossier_import</code>. */
@Entity
@Table(name = "dossier_import")
@DynamicInsert
public class DossierImport extends EntiteBase {
    public static final List<String> VALEURS_CLE_REPARTITION = List.of("VALEUR", "POIDS", "VOLUME", "QUANTITE");
    public static final List<String> VALEURS_STATUT = List.of("EN_COURS", "ARRIVE", "DEDOUANE", "CLOTURE");

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "numero_conteneur", length = 20)
    private String numeroConteneur;

    @Column(name = "numero_bl", length = 30)
    private String numeroBl;

    @Column(name = "pays_origine", length = 40)
    private String paysOrigine;

    @Column(name = "date_depart")
    private LocalDate dateDepart;

    @Column(name = "date_arrivee_port")
    private LocalDate dateArriveePort;

    @Column(name = "date_dedouanement")
    private LocalDate dateDedouanement;

    @Column(name = "transitaire", length = 100)
    private String transitaire;

    @Column(name = "cle_repartition", nullable = false, length = 10)
    private String cleRepartition = "VALEUR";

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "EN_COURS";

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getNumeroConteneur() { return numeroConteneur; }
    public void setNumeroConteneur(String numeroConteneur) { this.numeroConteneur = numeroConteneur; }

    public String getNumeroBl() { return numeroBl; }
    public void setNumeroBl(String numeroBl) { this.numeroBl = numeroBl; }

    public String getPaysOrigine() { return paysOrigine; }
    public void setPaysOrigine(String paysOrigine) { this.paysOrigine = paysOrigine; }

    public LocalDate getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDate dateDepart) { this.dateDepart = dateDepart; }

    public LocalDate getDateArriveePort() { return dateArriveePort; }
    public void setDateArriveePort(LocalDate dateArriveePort) { this.dateArriveePort = dateArriveePort; }

    public LocalDate getDateDedouanement() { return dateDedouanement; }
    public void setDateDedouanement(LocalDate dateDedouanement) { this.dateDedouanement = dateDedouanement; }

    public String getTransitaire() { return transitaire; }
    public void setTransitaire(String transitaire) { this.transitaire = transitaire; }

    public String getCleRepartition() { return cleRepartition; }
    public void setCleRepartition(String cleRepartition) { this.cleRepartition = cleRepartition; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
