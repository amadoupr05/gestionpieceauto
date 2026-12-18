package ci.globux.pieces.caisse.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Mouvements de caisse — table <code>mouvement_caisse</code>. */
@Entity
@Table(name = "mouvement_caisse")
@DynamicInsert
public class MouvementCaisse extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("DEPENSE", "APPORT", "RETRAIT", "VERSEMENT_BANQUE");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "session_caisse_id", nullable = false)
    private SessionCaisse sessionCaisse;

    @Column(name = "type", nullable = false, length = 16)
    private String type;

    @Column(name = "montant", nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "motif", nullable = false, length = 255)
    private String motif;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "date_mouvement", nullable = false)
    private LocalDateTime dateMouvement = LocalDateTime.now();

    public SessionCaisse getSessionCaisse() { return sessionCaisse; }
    public void setSessionCaisse(SessionCaisse sessionCaisse) { this.sessionCaisse = sessionCaisse; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public LocalDateTime getDateMouvement() { return dateMouvement; }
    public void setDateMouvement(LocalDateTime dateMouvement) { this.dateMouvement = dateMouvement; }

    @Override
    public String getLibelleAffichage() {
        return type + " n° " + getId();
    }
}
