package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.service.EmplacementService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Emplacements (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/emplacement")
public class EmplacementApi extends CrudApi<Emplacement, Long> {

    public EmplacementApi(EmplacementService service) {
        super(service);
    }
}
