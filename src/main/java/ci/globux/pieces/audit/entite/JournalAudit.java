package ci.globux.pieces.audit.entite;

import ci.globux.pieces.commun.Identifiable;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.DynamicInsert;

/** Journal d'audit — table <code>journal_audit</code>. */
@Entity
@Table(name = "journal_audit")
@DynamicInsert
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class JournalAudit implements Identifiable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "entite", nullable = false, length = 50)
    private String entite;

    @Column(name = "entite_id")
    private Long entiteId;

    @ColumnTransformer(write = "?::jsonb")
    @Column(name = "anciennes_valeurs", columnDefinition = "jsonb")
    private String anciennesValeurs;

    @ColumnTransformer(write = "?::jsonb")
    @Column(name = "nouvelles_valeurs", columnDefinition = "jsonb")
    private String nouvellesValeurs;

    @ColumnTransformer(write = "?::inet")
    @Column(name = "adresse_ip", columnDefinition = "inet")
    private String adresseIp;

    @Override
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JournalAudit autre)) return false;
        return getId() != null && getId().equals(autre.getId());
    }

    @Override
    public int hashCode() { return JournalAudit.class.hashCode(); }

    public LocalDateTime getDateAction() { return dateAction; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntite() { return entite; }
    public void setEntite(String entite) { this.entite = entite; }

    public Long getEntiteId() { return entiteId; }
    public void setEntiteId(Long entiteId) { this.entiteId = entiteId; }

    public String getAnciennesValeurs() { return anciennesValeurs; }
    public void setAnciennesValeurs(String anciennesValeurs) { this.anciennesValeurs = anciennesValeurs; }

    public String getNouvellesValeurs() { return nouvellesValeurs; }
    public void setNouvellesValeurs(String nouvellesValeurs) { this.nouvellesValeurs = nouvellesValeurs; }

    public String getAdresseIp() { return adresseIp; }
    public void setAdresseIp(String adresseIp) { this.adresseIp = adresseIp; }

    @Override
    public String getLibelleAffichage() {
        return action + " " + entite + " n° " + entiteId;
    }
}
