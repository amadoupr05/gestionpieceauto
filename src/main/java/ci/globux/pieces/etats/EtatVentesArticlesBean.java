package ci.globux.pieces.etats;

import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.service.MagasinService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component("etatVentesArticlesBean")
@ViewScoped
public class EtatVentesArticlesBean extends EtatBase {

    private final transient MagasinService magasinService;
    private Magasin magasin;

    public EtatVentesArticlesBean(EtatService etats, SocieteCourante societe, MagasinService magasinService) {
        super(etats, societe);
        this.magasinService = magasinService;
    }

    @Override
    protected List<Map<String, Object>> charger() {
        return etats.ventesParArticle(getDu(), getAu(), magasin == null ? null : magasin.getId());
    }

    public List<Magasin> completerMagasin(String q) { return magasinService.suggestions(q); }
    public Magasin getMagasin() { return magasin; }
    public void setMagasin(Magasin magasin) { this.magasin = magasin; }
}
