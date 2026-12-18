package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.SocieteRepository;
import ci.globux.pieces.referentiel.entite.Societe;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Sociétés. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class SocieteService extends CrudService<Societe, Long> {

    public SocieteService(SocieteRepository repository) {
        super(repository, repository, "id", List.of("raisonSociale", "ncc", "rccm", "regimeFiscal", "adresse", "telephone", "email", "logo"));
    }
}
