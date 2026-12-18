package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.MarqueVehicule;
import ci.globux.pieces.catalogue.service.MarqueVehiculeService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Marques de véhicules — page /catalogue/marque_vehicule.xhtml */
@Component("marqueVehiculeBean")
@ViewScoped
public class MarqueVehiculeBean extends CrudBean<MarqueVehicule, Long> {

    private final transient MarqueVehiculeService marqueVehiculeService;

    public MarqueVehiculeBean(MarqueVehiculeService marqueVehiculeService) {
        super(marqueVehiculeService);
        this.marqueVehiculeService = marqueVehiculeService;
    }

    @Override
    protected MarqueVehicule creer() { return new MarqueVehicule(); }

}
