package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.ModeleVehiculeRepository;
import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Modèles de véhicules. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ModeleVehiculeService extends CrudService<ModeleVehicule, Long> {

    public ModeleVehiculeService(ModeleVehiculeRepository repository) {
        super(repository, repository, "id", List.of("modele", "versionVehicule", "codeMoteur", "carburant", "type"));
    }
}
