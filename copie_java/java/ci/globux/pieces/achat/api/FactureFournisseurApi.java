package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.FactureFournisseur;
import ci.globux.pieces.achat.service.FactureFournisseurService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Factures fournisseurs (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/facture-fournisseur")
public class FactureFournisseurApi extends CrudApi<FactureFournisseur, Long> {

    public FactureFournisseurApi(FactureFournisseurService service) {
        super(service);
    }
}
