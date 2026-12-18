package ci.globux.pieces.tiers.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Devise;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.DynamicInsert;

/** Fournisseurs — table <code>fournisseur</code>. */
@Entity
@Table(name = "fournisseur")
@DynamicInsert
public class Fournisseur extends EntiteBase {
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;

    @Column(name = "pays", nullable = false, length = 40)
    private String pays = "Côte d'Ivoire";

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "devise_code", referencedColumnName = "code", nullable = false)
    private Devise devise;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "ncc", length = 20)
    private String ncc;

    @Column(name = "delai_livraison_jours")
    private Integer delaiLivraisonJours;

    @Column(name = "conditions_paiement", length = 100)
    private String conditionsPaiement;

    @Column(name = "solde", nullable = false, precision = 15, scale = 2, updatable = false)
    private BigDecimal solde = BigDecimal.ZERO;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }

    public Devise getDevise() { return devise; }
    public void setDevise(Devise devise) { this.devise = devise; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNcc() { return ncc; }
    public void setNcc(String ncc) { this.ncc = ncc; }

    public Integer getDelaiLivraisonJours() { return delaiLivraisonJours; }
    public void setDelaiLivraisonJours(Integer delaiLivraisonJours) { this.delaiLivraisonJours = delaiLivraisonJours; }

    public String getConditionsPaiement() { return conditionsPaiement; }
    public void setConditionsPaiement(String conditionsPaiement) { this.conditionsPaiement = conditionsPaiement; }

    public BigDecimal getSolde() { return solde; }
    public void setSolde(BigDecimal solde) { this.solde = solde; }

    @Override
    public String getLibelleAffichage() {
        return code + " — " + nom;
    }
}
