package ci.globux.pieces.vente.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.vente.depot.AffectationReglementRepository;
import ci.globux.pieces.vente.entite.AffectationReglement;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Affectations des règlements. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class AffectationReglementService extends CrudService<AffectationReglement, Long> {

    public AffectationReglementService(AffectationReglementRepository repository) {
        super(repository, repository, "id", List.of());
    }
}
