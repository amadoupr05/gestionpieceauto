package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.MagasinService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Dépôts — page /referentiel/depot.xhtml */
@Component("depotBean")
@ViewScoped
public class DepotBean extends CrudBean<Depot, Long> {

    private final transient DepotService depotService;
    private final transient MagasinService magasinService;

    public DepotBean(DepotService depotService, MagasinService magasinService) {
        super(depotService);
        this.depotService = depotService;
        this.magasinService = magasinService;
    }

    @Override
    protected Depot creer() { return new Depot(); }

    public List<Magasin> completerMagasin(String requete) {
        return magasinService.suggestions(requete);
    }

    public List<String> getValeursType() { return Depot.VALEURS_TYPE; }
}
