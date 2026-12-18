package ci.globux.pieces.caisse.web;

import ci.globux.pieces.caisse.entite.Caisse;
import ci.globux.pieces.caisse.service.CaisseService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.service.MagasinService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Caisses — page /caisse/caisse.xhtml */
@Component("caisseBean")
@ViewScoped
public class CaisseBean extends CrudBean<Caisse, Long> {

    private final transient CaisseService caisseService;
    private final transient MagasinService magasinService;

    public CaisseBean(CaisseService caisseService, MagasinService magasinService) {
        super(caisseService);
        this.caisseService = caisseService;
        this.magasinService = magasinService;
    }

    @Override
    protected Caisse creer() { return new Caisse(); }

    public List<Magasin> completerMagasin(String requete) {
        return magasinService.suggestions(requete);
    }
}
