package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.DossierImportRepository;
import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Dossiers d'importation. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class DossierImportService extends CrudService<DossierImport, Long> {

    public DossierImportService(DossierImportRepository repository) {
        super(repository, repository, "id", List.of("numero", "numeroConteneur", "numeroBl", "paysOrigine", "transitaire", "cleRepartition", "statut"));
    }
}
