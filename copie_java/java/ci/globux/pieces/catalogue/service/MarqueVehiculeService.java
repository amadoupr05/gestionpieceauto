package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.MarqueVehiculeRepository;
import ci.globux.pieces.catalogue.entite.MarqueVehicule;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Marques de véhicules. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class MarqueVehiculeService extends CrudService<MarqueVehicule, Long> {

    public MarqueVehiculeService(MarqueVehiculeRepository repository) {
        super(repository, repository, "id", List.of("nom"));
    }
}
