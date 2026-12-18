package ci.globux.pieces.tiers.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.referentiel.service.DeviseService;
import ci.globux.pieces.tiers.entite.Fournisseur;
import ci.globux.pieces.tiers.service.FournisseurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Fournisseurs — page /tiers/fournisseur.xhtml */
@Component("fournisseurBean")
@ViewScoped
public class FournisseurBean extends CrudBean<Fournisseur, Long> {

    private final transient FournisseurService fournisseurService;
    private final transient DeviseService deviseService;

    public FournisseurBean(FournisseurService fournisseurService, DeviseService deviseService) {
        super(fournisseurService);
        this.fournisseurService = fournisseurService;
        this.deviseService = deviseService;
    }

    @Override
    protected Fournisseur creer() { return new Fournisseur(); }

    public List<Devise> completerDevise(String requete) {
        return deviseService.suggestions(requete);
    }
}
