package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.EmplacementService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Emplacements — page /referentiel/emplacement.xhtml */
@Component("emplacementBean")
@ViewScoped
public class EmplacementBean extends CrudBean<Emplacement, Long> {

    private final transient EmplacementService emplacementService;
    private final transient DepotService depotService;

    public EmplacementBean(EmplacementService emplacementService, DepotService depotService) {
        super(emplacementService);
        this.emplacementService = emplacementService;
        this.depotService = depotService;
    }

    @Override
    protected Emplacement creer() { return new Emplacement(); }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }
}
