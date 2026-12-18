package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.DynamicInsert;

/** Utilisateurs — table <code>utilisateur</code>. */
@Entity
@Table(name = "utilisateur")
@DynamicInsert
public class Utilisateur extends EntiteBase {
    @Column(name = "nom", nullable = false, length = 80)
    private String nom;

    @Column(name = "prenom", length = 80)
    private String prenom;

    @Column(name = "login", nullable = false, unique = true, length = 50)
    private String login;

    @JsonIgnore
    @Column(name = "mot_de_passe_hash", nullable = false, length = 255)
    private String motDePasseHash;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "magasin_id")
    private Magasin magasin;

    @Column(name = "plafond_remise_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal plafondRemisePct = BigDecimal.ZERO;

    @Column(name = "actif", nullable = false)
    private Boolean actif = Boolean.TRUE;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public Magasin getMagasin() { return magasin; }
    public void setMagasin(Magasin magasin) { this.magasin = magasin; }

    public BigDecimal getPlafondRemisePct() { return plafondRemisePct; }
    public void setPlafondRemisePct(BigDecimal plafondRemisePct) { this.plafondRemisePct = plafondRemisePct; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(LocalDateTime derniereConnexion) { this.derniereConnexion = derniereConnexion; }

    @Override
    public String getLibelleAffichage() {
        return nom + (prenom != null ? " " + prenom : "") + " (" + login + ")";
    }
}
