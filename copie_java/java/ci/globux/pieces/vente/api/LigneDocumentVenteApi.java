package ci.globux.pieces.vente.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import ci.globux.pieces.vente.service.LigneDocumentVenteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Lignes des documents de vente (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/ligne-document-vente")
public class LigneDocumentVenteApi extends CrudApi<LigneDocumentVente, Long> {

    public LigneDocumentVenteApi(LigneDocumentVenteService service) {
        super(service);
    }
}
