package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.MarqueVehicule;
import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import ci.globux.pieces.catalogue.service.MarqueVehiculeService;
import ci.globux.pieces.catalogue.service.ModeleVehiculeService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Modèles de véhicules — page /catalogue/modele_vehicule.xhtml */
@Component("modeleVehiculeBean")
@ViewScoped
public class ModeleVehiculeBean extends CrudBean<ModeleVehicule, Long> {

    private final transient ModeleVehiculeService modeleVehiculeService;
    private final transient MarqueVehiculeService marqueVehiculeService;

    public ModeleVehiculeBean(ModeleVehiculeService modeleVehiculeService, MarqueVehiculeService marqueVehiculeService) {
        super(modeleVehiculeService);
        this.modeleVehiculeService = modeleVehiculeService;
        this.marqueVehiculeService = marqueVehiculeService;
    }

    @Override
    protected ModeleVehicule creer() { return new ModeleVehicule(); }

    public List<MarqueVehicule> completerMarqueVehicule(String requete) {
        return marqueVehiculeService.suggestions(requete);
    }

    public List<String> getValeursCarburant() { return ModeleVehicule.VALEURS_CARBURANT; }

    public List<String> getValeursType() { return ModeleVehicule.VALEURS_TYPE; }
}
