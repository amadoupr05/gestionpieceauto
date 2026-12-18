package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.FraisImportRepository;
import ci.globux.pieces.achat.entite.FraisImport;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Frais d'importation. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class FraisImportService extends CrudService<FraisImport, Long> {

    public FraisImportService(FraisImportRepository repository) {
        super(repository, repository, "id", List.of("type", "pieceJustificative"));
    }
}
