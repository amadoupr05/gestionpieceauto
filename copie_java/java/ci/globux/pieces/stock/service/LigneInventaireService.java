package ci.globux.pieces.stock.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.stock.depot.LigneInventaireRepository;
import ci.globux.pieces.stock.entite.LigneInventaire;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Lignes d'inventaires. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class LigneInventaireService extends CrudService<LigneInventaire, Long> {

    public LigneInventaireService(LigneInventaireRepository repository) {
        super(repository, repository, "id", List.of(
                "inventaire.numero", "article.referenceInterne", "article.designation", "emplacement.code"));
    }
}
