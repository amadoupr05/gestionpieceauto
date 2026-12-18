package ci.globux.pieces.caisse.service;

import ci.globux.pieces.caisse.depot.ModePaiementRepository;
import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Modes de paiement. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class ModePaiementService extends CrudService<ModePaiement, Long> {

    public ModePaiementService(ModePaiementRepository repository) {
        super(repository, repository, "id", List.of("code", "libelle"));
    }
}
