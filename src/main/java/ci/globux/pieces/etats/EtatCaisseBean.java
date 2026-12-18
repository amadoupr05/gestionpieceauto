package ci.globux.pieces.etats;

import ci.globux.pieces.commun.SocieteCourante;
import jakarta.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Journal de caisse : encaissements par mode de paiement + mouvements de caisse. */
@Component("etatCaisseBean")
@ViewScoped
public class EtatCaisseBean extends EtatBase {

    private List<Map<String, Object>> mouvements = List.of();

    public EtatCaisseBean(EtatService etats, SocieteCourante societe) {
        super(etats, societe);
    }

    @Override
    protected List<Map<String, Object>> charger() {
        mouvements = etats.mouvementsCaisse(getDu(), getAu());
        return etats.encaissements(getDu(), getAu());
    }

    public List<Map<String, Object>> getMouvements() { return mouvements; }
    public BigDecimal getTotalMouvements() { return total(mouvements, "montant"); }
    public BigDecimal getSolde() { return total("montant").add(getTotalMouvements()); }
}
