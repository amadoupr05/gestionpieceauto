package ci.globux.pieces.tiers.web;

import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.catalogue.service.CategoriePrixService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.service.ClientService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Clients — page /tiers/client.xhtml */
@Component("clientBean")
@ViewScoped
public class ClientBean extends CrudBean<Client, Long> {

    private final transient ClientService clientService;
    private final transient CategoriePrixService categoriePrixService;

    public ClientBean(ClientService clientService, CategoriePrixService categoriePrixService) {
        super(clientService);
        this.clientService = clientService;
        this.categoriePrixService = categoriePrixService;
    }

    @Override
    protected Client creer() { return new Client(); }

    public List<CategoriePrix> completerCategoriePrix(String requete) {
        return categoriePrixService.suggestions(requete);
    }

    public List<String> getValeursType() { return Client.VALEURS_TYPE; }
}
