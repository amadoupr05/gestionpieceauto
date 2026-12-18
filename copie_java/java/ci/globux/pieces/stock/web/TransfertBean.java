package ci.globux.pieces.stock.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.stock.entite.Transfert;
import ci.globux.pieces.stock.service.TransfertService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Transferts entre dépôts — page /stock/transfert.xhtml */
@Component("transfertBean")
@ViewScoped
public class TransfertBean extends CrudBean<Transfert, Long> {

    private final transient TransfertService transfertService;
    private final transient DepotService depotService;

    public TransfertBean(TransfertService transfertService, DepotService depotService) {
        super(transfertService);
        this.transfertService = transfertService;
        this.depotService = depotService;
    }

    @Override
    protected Transfert creer() { return new Transfert(); }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return Transfert.VALEURS_STATUT; }
}
