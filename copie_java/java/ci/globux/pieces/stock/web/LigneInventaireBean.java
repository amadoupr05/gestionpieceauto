package ci.globux.pieces.stock.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.EmplacementService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import ci.globux.pieces.stock.entite.Inventaire;
import ci.globux.pieces.stock.entite.LigneInventaire;
import ci.globux.pieces.stock.service.InventaireService;
import ci.globux.pieces.stock.service.LigneInventaireService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Lignes d'inventaires — page /stock/ligne_inventaire.xhtml */
@Component("ligneInventaireBean")
@ViewScoped
public class LigneInventaireBean extends CrudBean<LigneInventaire, Long> {

    private final transient LigneInventaireService ligneInventaireService;
    private final transient InventaireService inventaireService;
    private final transient ArticleService articleService;
    private final transient EmplacementService emplacementService;
    private final transient UtilisateurService utilisateurService;

    public LigneInventaireBean(LigneInventaireService ligneInventaireService, InventaireService inventaireService, ArticleService articleService, EmplacementService emplacementService, UtilisateurService utilisateurService) {
        super(ligneInventaireService);
        this.ligneInventaireService = ligneInventaireService;
        this.inventaireService = inventaireService;
        this.articleService = articleService;
        this.emplacementService = emplacementService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected LigneInventaire creer() { return new LigneInventaire(); }

    public List<Inventaire> completerInventaire(String requete) {
        return inventaireService.suggestions(requete);
    }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<Emplacement> completerEmplacement(String requete) {
        return emplacementService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }
}
