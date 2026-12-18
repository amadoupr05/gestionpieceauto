package ci.globux.pieces.vente.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.vente.depot.LigneDocumentVenteRepository;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Lignes des documents de vente. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class LigneDocumentVenteService extends CrudService<LigneDocumentVente, Long> {

    public LigneDocumentVenteService(LigneDocumentVenteRepository repository) {
        super(repository, repository, "id", List.of("designation"));
    }
}
