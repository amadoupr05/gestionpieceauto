package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.achat.entite.LigneReception;
import ci.globux.pieces.achat.entite.Reception;
import ci.globux.pieces.achat.service.LigneCommandeAchatService;
import ci.globux.pieces.achat.service.LigneReceptionService;
import ci.globux.pieces.achat.service.ReceptionService;
import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Emplacement;
import ci.globux.pieces.referentiel.service.EmplacementService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Lignes de réceptions — page /achat/ligne_reception.xhtml */
@Component("ligneReceptionBean")
@ViewScoped
public class LigneReceptionBean extends CrudBean<LigneReception, Long> {

    private final transient LigneReceptionService ligneReceptionService;
    private final transient ReceptionService receptionService;
    private final transient LigneCommandeAchatService ligneCommandeAchatService;
    private final transient ArticleService articleService;
    private final transient EmplacementService emplacementService;

    public LigneReceptionBean(LigneReceptionService ligneReceptionService, ReceptionService receptionService, LigneCommandeAchatService ligneCommandeAchatService, ArticleService articleService, EmplacementService emplacementService) {
        super(ligneReceptionService);
        this.ligneReceptionService = ligneReceptionService;
        this.receptionService = receptionService;
        this.ligneCommandeAchatService = ligneCommandeAchatService;
        this.articleService = articleService;
        this.emplacementService = emplacementService;
    }

    @Override
    protected LigneReception creer() { return new LigneReception(); }

    public List<Reception> completerReception(String requete) {
        return receptionService.suggestions(requete);
    }

    public List<LigneCommandeAchat> completerLigneCommandeAchat(String requete) {
        return ligneCommandeAchatService.suggestions(requete);
    }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<Emplacement> completerEmplacement(String requete) {
        return emplacementService.suggestions(requete);
    }
}
