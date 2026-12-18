package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.FraisImport;
import ci.globux.pieces.achat.service.FraisImportService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Frais d'importation (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/frais-import")
public class FraisImportApi extends CrudApi<FraisImport, Long> {

    public FraisImportApi(FraisImportService service) {
        super(service);
    }
}
