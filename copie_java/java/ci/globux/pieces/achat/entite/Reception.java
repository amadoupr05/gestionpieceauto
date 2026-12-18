package ci.globux.pieces.achat.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Réceptions fournisseurs — table <code>reception</code>. */
@Entity
@Table(name = "reception")
@DynamicInsert
public class Reception extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("BROUILLON", "VALIDEE");

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "commande_achat_id", nullable = false)
    private CommandeAchat commandeAchat;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @Column(name = "date_reception", nullable = false)
    private LocalDateTime dateReception = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "recu_par", nullable = false)
    private Utilisateur recuPar;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "BROUILLON";

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public CommandeAchat getCommandeAchat() { return commandeAchat; }
    public void setCommandeAchat(CommandeAchat commandeAchat) { this.commandeAchat = commandeAchat; }

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public LocalDateTime getDateReception() { return dateReception; }
    public void setDateReception(LocalDateTime dateReception) { this.dateReception = dateReception; }

    public Utilisateur getRecuPar() { return recuPar; }
    public void setRecuPar(Utilisateur recuPar) { this.recuPar = recuPar; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
