package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.entite.Compatibilite;
import ci.globux.pieces.catalogue.entite.ModeleVehicule;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.catalogue.service.CompatibiliteService;
import ci.globux.pieces.catalogue.service.ModeleVehiculeService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Compatibilités pièces / véhicules — page /catalogue/compatibilite.xhtml */
@Component("compatibiliteBean")
@ViewScoped
public class CompatibiliteBean extends CrudBean<Compatibilite, Long> {

    private final transient CompatibiliteService compatibiliteService;
    private final transient ArticleService articleService;
    private final transient ModeleVehiculeService modeleVehiculeService;

    public CompatibiliteBean(CompatibiliteService compatibiliteService, ArticleService articleService, ModeleVehiculeService modeleVehiculeService) {
        super(compatibiliteService);
        this.compatibiliteService = compatibiliteService;
        this.articleService = articleService;
        this.modeleVehiculeService = modeleVehiculeService;
    }

    @Override
    protected Compatibilite creer() { return new Compatibilite(); }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<ModeleVehicule> completerModeleVehicule(String requete) {
        return modeleVehiculeService.suggestions(requete);
    }
}
