package ci.globux.pieces.tiers.web;

import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import ci.globux.pieces.catalogue.service.ModeleVehiculeService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.entite.VehiculeClient;
import ci.globux.pieces.tiers.service.ClientService;
import ci.globux.pieces.tiers.service.VehiculeClientService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Véhicules des clients — page /tiers/vehicule_client.xhtml */
@Component("vehiculeClientBean")
@ViewScoped
public class VehiculeClientBean extends CrudBean<VehiculeClient, Long> {

    private final transient VehiculeClientService vehiculeClientService;
    private final transient ClientService clientService;
    private final transient ModeleVehiculeService modeleVehiculeService;

    public VehiculeClientBean(VehiculeClientService vehiculeClientService, ClientService clientService, ModeleVehiculeService modeleVehiculeService) {
        super(vehiculeClientService);
        this.vehiculeClientService = vehiculeClientService;
        this.clientService = clientService;
        this.modeleVehiculeService = modeleVehiculeService;
    }

    @Override
    protected VehiculeClient creer() { return new VehiculeClient(); }

    public List<Client> completerClient(String requete) {
        return clientService.suggestions(requete);
    }

    public List<ModeleVehicule> completerModeleVehicule(String requete) {
        return modeleVehiculeService.suggestions(requete);
    }
}
