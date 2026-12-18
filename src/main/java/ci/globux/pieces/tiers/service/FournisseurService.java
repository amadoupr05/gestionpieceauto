package ci.globux.pieces.tiers.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.tiers.depot.FournisseurRepository;
import ci.globux.pieces.tiers.entite.Fournisseur;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Fournisseurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class FournisseurService extends CrudService<Fournisseur, Long> {

    public FournisseurService(FournisseurRepository repository) {
        super(repository, repository, "id", List.of("code", "nom", "pays", "telephone", "email", "ncc", "conditionsPaiement"));
    }
}
