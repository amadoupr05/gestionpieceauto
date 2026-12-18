package ci.globux.pieces.vente.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.vente.entite.AffectationReglement;
import ci.globux.pieces.vente.service.AffectationReglementService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Affectations des règlements (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/affectation-reglement")
public class AffectationReglementApi extends CrudApi<AffectationReglement, Long> {

    public AffectationReglementApi(AffectationReglementService service) {
        super(service);
    }
}
