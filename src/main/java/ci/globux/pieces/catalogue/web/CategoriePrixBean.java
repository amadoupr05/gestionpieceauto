package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.CategoriePrix;
import ci.globux.pieces.catalogue.service.CategoriePrixService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Catégories de prix — page /catalogue/categorie_prix.xhtml */
@Component("categoriePrixBean")
@ViewScoped
public class CategoriePrixBean extends CrudBean<CategoriePrix, Long> {

    private final transient CategoriePrixService categoriePrixService;

    public CategoriePrixBean(CategoriePrixService categoriePrixService) {
        super(categoriePrixService);
        this.categoriePrixService = categoriePrixService;
    }

    @Override
    protected CategoriePrix creer() { return new CategoriePrix(); }

}
