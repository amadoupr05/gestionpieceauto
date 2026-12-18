package ci.globux.pieces.vente.api;

import ci.globux.pieces.commun.CrudApi;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Devis, commandes et factures (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/document-vente")
public class DocumentVenteApi extends CrudApi<DocumentVente, Long> {

    public DocumentVenteApi(DocumentVenteService service) {
        super(service);
    }
}
