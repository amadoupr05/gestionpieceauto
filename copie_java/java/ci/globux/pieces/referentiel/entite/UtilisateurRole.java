package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

/** Rôles des utilisateurs — table <code>utilisateur_role</code>. */
@Entity
@Table(name = "utilisateur_role")
@DynamicInsert
public class UtilisateurRole extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "magasin_id")
    private Magasin magasin;

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Magasin getMagasin() { return magasin; }
    public void setMagasin(Magasin magasin) { this.magasin = magasin; }

    @Override
    public String getLibelleAffichage() {
        return "Attribution n° " + getId();
    }
}
