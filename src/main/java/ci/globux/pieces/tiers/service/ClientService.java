package ci.globux.pieces.tiers.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.tiers.depot.ClientRepository;
import ci.globux.pieces.tiers.entite.Client;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Clients. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ClientService extends CrudService<Client, Long> {

    public ClientService(ClientRepository repository) {
        super(repository, repository, "id", List.of("code", "type", "nom", "telephone", "email", "adresse", "ncc", "rccm"));
    }
}
