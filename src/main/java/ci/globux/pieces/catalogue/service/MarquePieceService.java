package ci.globux.pieces.catalogue.service;

import ci.globux.pieces.catalogue.depot.MarquePieceRepository;
import ci.globux.pieces.catalogue.entite.MarquePiece;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Marques de pièces. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class MarquePieceService extends CrudService<MarquePiece, Long> {

    public MarquePieceService(MarquePieceRepository repository) {
        super(repository, repository, "id", List.of("nom", "pays", "type"));
    }
}
