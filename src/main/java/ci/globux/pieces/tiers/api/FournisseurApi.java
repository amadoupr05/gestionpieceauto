package ci.globux.pieces.tiers.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.tiers.entite.Fournisseur;
import ci.globux.pieces.tiers.service.FournisseurService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Fournisseurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/fournisseur")
public class FournisseurApi extends CrudApi<Fournisseur, Long> {

    public FournisseurApi(FournisseurService service) {
        super(service);
    }
}
