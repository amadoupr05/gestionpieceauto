package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.Famille;
import ci.globux.pieces.catalogue.service.FamilleService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Familles de pièces — page /catalogue/famille.xhtml */
@Component("familleBean")
@ViewScoped
public class FamilleBean extends CrudBean<Famille, Long> {

    private final transient FamilleService familleService;

    public FamilleBean(FamilleService familleService) {
        super(familleService);
        this.familleService = familleService;
    }

    @Override
    protected Famille creer() { return new Famille(); }

    public List<Famille> completerFamille(String requete) {
        return familleService.suggestions(requete);
    }
}
