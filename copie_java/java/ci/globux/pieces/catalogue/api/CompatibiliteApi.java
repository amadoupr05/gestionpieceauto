package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.Compatibilite;
import ci.globux.pieces.catalogue.service.CompatibiliteService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Compatibilités pièces / véhicules (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/compatibilite")
public class CompatibiliteApi extends CrudApi<Compatibilite, Long> {

    public CompatibiliteApi(CompatibiliteService service) {
        super(service);
    }
}
