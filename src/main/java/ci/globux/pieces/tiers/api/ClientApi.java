package ci.globux.pieces.tiers.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.service.ClientService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Clients (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/client")
public class ClientApi extends CrudApi<Client, Long> {

    public ClientApi(ClientService service) {
        super(service);
    }
}
