package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Societe;
import ci.globux.pieces.referentiel.service.MagasinService;
import ci.globux.pieces.referentiel.service.SocieteService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Magasins — page /referentiel/magasin.xhtml */
@Component("magasinBean")
@ViewScoped
public class MagasinBean extends CrudBean<Magasin, Long> {

    private final transient MagasinService magasinService;
    private final transient SocieteService societeService;

    public MagasinBean(MagasinService magasinService, SocieteService societeService) {
        super(magasinService);
        this.magasinService = magasinService;
        this.societeService = societeService;
    }

    @Override
    protected Magasin creer() { return new Magasin(); }

    public List<Societe> completerSociete(String requete) {
        return societeService.suggestions(requete);
    }
}
