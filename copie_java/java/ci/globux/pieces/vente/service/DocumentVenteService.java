package ci.globux.pieces.vente.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.vente.depot.DocumentVenteRepository;
import ci.globux.pieces.vente.entite.DocumentVente;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Devis, commandes et factures. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class DocumentVenteService extends CrudService<DocumentVente, Long> {

    public DocumentVenteService(DocumentVenteRepository repository) {
        super(repository, repository, "id", List.of("type", "numero", "statut", "fneNumero", "fneStatut"));
    }
}
