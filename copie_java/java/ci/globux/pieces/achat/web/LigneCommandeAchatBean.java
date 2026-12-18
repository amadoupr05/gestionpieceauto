package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.achat.service.CommandeAchatService;
import ci.globux.pieces.achat.service.LigneCommandeAchatService;
import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Lignes de commandes fournisseurs — page /achat/ligne_commande_achat.xhtml */
@Component("ligneCommandeAchatBean")
@ViewScoped
public class LigneCommandeAchatBean extends CrudBean<LigneCommandeAchat, Long> {

    private final transient LigneCommandeAchatService ligneCommandeAchatService;
    private final transient CommandeAchatService commandeAchatService;
    private final transient ArticleService articleService;

    public LigneCommandeAchatBean(LigneCommandeAchatService ligneCommandeAchatService, CommandeAchatService commandeAchatService, ArticleService articleService) {
        super(ligneCommandeAchatService);
        this.ligneCommandeAchatService = ligneCommandeAchatService;
        this.commandeAchatService = commandeAchatService;
        this.articleService = articleService;
    }

    @Override
    protected LigneCommandeAchat creer() { return new LigneCommandeAchat(); }

    public List<CommandeAchat> completerCommandeAchat(String requete) {
        return commandeAchatService.suggestions(requete);
    }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }
}
