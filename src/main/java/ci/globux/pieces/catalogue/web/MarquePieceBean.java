package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.MarquePiece;
import ci.globux.pieces.catalogue.service.MarquePieceService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Marques de pièces — page /catalogue/marque_piece.xhtml */
@Component("marquePieceBean")
@ViewScoped
public class MarquePieceBean extends CrudBean<MarquePiece, Long> {

    private final transient MarquePieceService marquePieceService;

    public MarquePieceBean(MarquePieceService marquePieceService) {
        super(marquePieceService);
        this.marquePieceService = marquePieceService;
    }

    @Override
    protected MarquePiece creer() { return new MarquePiece(); }

    public List<String> getValeursType() { return MarquePiece.VALEURS_TYPE; }
}
