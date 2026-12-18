package ci.globux.pieces.tiers.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.tiers.depot.VehiculeClientRepository;
import ci.globux.pieces.tiers.entite.VehiculeClient;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Véhicules des clients. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class VehiculeClientService extends CrudService<VehiculeClient, Long> {

    public VehiculeClientService(VehiculeClientRepository repository) {
        super(repository, repository, "id", List.of("immatriculation", "vin"));
    }
}
