package ci.globux.pieces.achat.api;

import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.achat.service.DossierImportService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Dossiers d'importation (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/dossier-import")
public class DossierImportApi extends CrudApi<DossierImport, Long> {

    public DossierImportApi(DossierImportService service) {
        super(service);
    }
}
