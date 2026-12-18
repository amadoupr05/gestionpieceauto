package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Sociétés — table <code>societe</code>. */
@Entity
@Table(name = "societe")
@DynamicInsert
public class Societe extends EntiteBase {
    public static final List<String> VALEURS_REGIME_FISCAL = List.of("RNI", "RSI", "RME", "TEE", "AUTRE");

    @Column(name = "raison_sociale", nullable = false, length = 150)
    private String raisonSociale;

    @Column(name = "ncc", nullable = false, unique = true, length = 20)
    private String ncc;

    @Column(name = "rccm", length = 30)
    private String rccm;

    @Column(name = "regime_fiscal", nullable = false, length = 20)
    private String regimeFiscal;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "logo", length = 255)
    private String logo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "devise_defaut", nullable = false)
    private Devise deviseDefaut;

    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }

    public String getNcc() { return ncc; }
    public void setNcc(String ncc) { this.ncc = ncc; }

    public String getRccm() { return rccm; }
    public void setRccm(String rccm) { this.rccm = rccm; }

    public String getRegimeFiscal() { return regimeFiscal; }
    public void setRegimeFiscal(String regimeFiscal) { this.regimeFiscal = regimeFiscal; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public Devise getDeviseDefaut() { return deviseDefaut; }
    public void setDeviseDefaut(Devise deviseDefaut) { this.deviseDefaut = deviseDefaut; }

    @Override
    public String getLibelleAffichage() {
        return raisonSociale;
    }
}
