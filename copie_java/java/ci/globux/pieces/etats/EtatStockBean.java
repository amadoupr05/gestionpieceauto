package ci.globux.pieces.etats;

import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.service.DepotService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component("etatStockBean")
@ViewScoped
public class EtatStockBean extends EtatBase {

    private final transient DepotService depotService;
    private Depot depot;
    private boolean seulementAlertes;

    public EtatStockBean(EtatService etats, SocieteCourante societe, DepotService depotService) {
        super(etats, societe);
        this.depotService = depotService;
    }

    @Override
    protected List<Map<String, Object>> charger() {
        return etats.stock(depot == null ? null : depot.getId(), seulementAlertes);
    }

    public List<Depot> completerDepot(String q) { return depotService.suggestions(q); }
    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }
    public boolean isSeulementAlertes() { return seulementAlertes; }
    public void setSeulementAlertes(boolean seulementAlertes) { this.seulementAlertes = seulementAlertes; }
}
