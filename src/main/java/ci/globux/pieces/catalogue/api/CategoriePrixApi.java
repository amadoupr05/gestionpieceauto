package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.catalogue.service.CategoriePrixService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Catégories de prix (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/categorie-prix")
public class CategoriePrixApi extends CrudApi<CategoriePrix, Long> {

    public CategoriePrixApi(CategoriePrixService service) {
        super(service);
    }
}
