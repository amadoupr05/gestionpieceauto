package ci.globux.pieces.catalogue.api;

import ci.globux.pieces.catalogue.entite.MarquePiece;
import ci.globux.pieces.catalogue.service.MarquePieceService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Marques de pièces (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/marque-piece")
public class MarquePieceApi extends CrudApi<MarquePiece, Long> {

    public MarquePieceApi(MarquePieceService service) {
        super(service);
    }
}
