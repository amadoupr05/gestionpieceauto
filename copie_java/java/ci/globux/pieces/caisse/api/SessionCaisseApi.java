package ci.globux.pieces.caisse.api;

import ci.globux.pieces.caisse.entite.SessionCaisse;
import ci.globux.pieces.caisse.service.SessionCaisseService;
import ci.globux.pieces.commun.CrudApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST : Sessions de caisse (pour l'application mobile et la caisse hors ligne). */
@RestController
@RequestMapping("/api/session-caisse")
public class SessionCaisseApi extends CrudApi<SessionCaisse, Long> {

    public SessionCaisseApi(SessionCaisseService service) {
        super(service);
    }
}
