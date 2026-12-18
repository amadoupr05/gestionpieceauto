package ci.globux.pieces.tiers.entite;

import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Clients — table <code>client</code>. */
@Entity
@Table(name = "client")
@DynamicInsert
public class Client extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("PARTICULIER", "GARAGE", "REVENDEUR", "ENTREPRISE");

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "type", nullable = false, length = 12)
    private String type;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "ncc", length = 20)
    private String ncc;

    @Column(name = "rccm", length = 30)
    private String rccm;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categorie_prix_id", nullable = false)
    private CategoriePrix categoriePrix;

    @Column(name = "plafond_credit", nullable = false, precision = 15, scale = 2)
    private BigDecimal plafondCredit = BigDecimal.ZERO;

    @Column(name = "delai_paiement_jours", nullable = false)
    private Integer delaiPaiementJours = 0;

    @Column(name = "solde", nullable = false, precision = 15, scale = 2, updatable = false)
    private BigDecimal solde = BigDecimal.ZERO;

    @Column(name = "bloque", nullable = false)
    private Boolean bloque = Boolean.FALSE;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getNcc() { return ncc; }
    public void setNcc(String ncc) { this.ncc = ncc; }

    public String getRccm() { return rccm; }
    public void setRccm(String rccm) { this.rccm = rccm; }

    public CategoriePrix getCategoriePrix() { return categoriePrix; }
    public void setCategoriePrix(CategoriePrix categoriePrix) { this.categoriePrix = categoriePrix; }

    public BigDecimal getPlafondCredit() { return plafondCredit; }
    public void setPlafondCredit(BigDecimal plafondCredit) { this.plafondCredit = plafondCredit; }

    public Integer getDelaiPaiementJours() { return delaiPaiementJours; }
    public void setDelaiPaiementJours(Integer delaiPaiementJours) { this.delaiPaiementJours = delaiPaiementJours; }

    public BigDecimal getSolde() { return solde; }
    public void setSolde(BigDecimal solde) { this.solde = solde; }

    public Boolean getBloque() { return bloque; }
    public void setBloque(Boolean bloque) { this.bloque = bloque; }

    @Override
    public String getLibelleAffichage() {
        return code + " — " + nom;
    }
}
