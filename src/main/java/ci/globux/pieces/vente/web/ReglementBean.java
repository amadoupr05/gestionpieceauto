package ci.globux.pieces.vente.web;

import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.caisse.service.ModePaiementService;
import ci.globux.pieces.caisse.service.SessionCaisseService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.service.ClientService;
import ci.globux.pieces.vente.entite.Reglement;
import ci.globux.pieces.vente.service.ReglementService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Règlements clients — page /vente/reglement.xhtml */
@Component("reglementBean")
@ViewScoped
public class ReglementBean extends CrudBean<Reglement, Long> {

    private final transient ReglementService reglementService;
    private final transient ClientService clientService;
    private final transient ModePaiementService modePaiementService;
    private final transient SessionCaisseService sessionCaisseService;

    public ReglementBean(ReglementService reglementService, ClientService clientService, ModePaiementService modePaiementService, SessionCaisseService sessionCaisseService) {
        super(reglementService);
        this.reglementService = reglementService;
        this.clientService = clientService;
        this.modePaiementService = modePaiementService;
        this.sessionCaisseService = sessionCaisseService;
    }

    @Override
    protected Reglement creer() { return new Reglement(); }

    public List<Client> completerClient(String requete) {
        return clientService.suggestions(requete);
    }

    public List<ModePaiement> completerModePaiement(String requete) {
        return modePaiementService.suggestions(requete);
    }

    public List<SessionCaisse> completerSessionCaisse(String requete) {
        return sessionCaisseService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return Reglement.VALEURS_STATUT; }
}
