package ci.globux.pieces.referentiel.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.referentiel.entite.Societe;
import ci.globux.pieces.referentiel.service.SocieteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Sociétés (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/societe")
public class SocieteApi extends CrudApi<Societe, Long> {

    public SocieteApi(SocieteService service) {
        super(service);
    }
}
