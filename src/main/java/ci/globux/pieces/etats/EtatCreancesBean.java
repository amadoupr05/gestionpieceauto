package ci.globux.pieces.etats;

import ci.globux.pieces.commun.SocieteCourante;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component("etatCreancesBean")
@ViewScoped
public class EtatCreancesBean extends EtatBase {


    public EtatCreancesBean(EtatService etats, SocieteCourante societe) {
        super(etats, societe);

    }

    @Override
    protected List<Map<String, Object>> charger() {
        return etats.creances();
    }
}
