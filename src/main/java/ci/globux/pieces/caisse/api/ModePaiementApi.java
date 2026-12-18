package ci.globux.pieces.caisse.api;

import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.caisse.service.ModePaiementService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Modes de paiement (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/mode-paiement")
public class ModePaiementApi extends CrudApi<ModePaiement, Long> {

    public ModePaiementApi(ModePaiementService service) {
        super(service);
    }
}
