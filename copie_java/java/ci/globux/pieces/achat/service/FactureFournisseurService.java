package ci.globux.pieces.achat.service;

import ci.globux.pieces.achat.depot.FactureFournisseurRepository;
import ci.globux.pieces.achat.entite.FactureFournisseur;
import ci.globux.pieces.commun.CrudService;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Factures fournisseurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class FactureFournisseurService extends CrudService<FactureFournisseur, Long> {

    public FactureFournisseurService(FactureFournisseurRepository repository) {
        super(repository, repository, "id", List.of("numeroFournisseur", "statut"));
    }
}
