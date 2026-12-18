package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.TaxeRepository;
import ci.globux.pieces.referentiel.entite.Taxe;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Taxes. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class TaxeService extends CrudService<Taxe, Long> {

    public TaxeService(TaxeRepository repository) {
        super(repository, repository, "id", List.of("code", "libelle"));
    }
}
