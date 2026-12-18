package ci.globux.pieces.vente.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.referentiel.entite.Taxe;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.DepotService;
import ci.globux.pieces.referentiel.service.TaxeService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteService;
import ci.globux.pieces.vente.service.LigneDocumentVenteService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Lignes des documents de vente — page /vente/ligne_document_vente.xhtml */
@Component("ligneDocumentVenteBean")
@ViewScoped
public class LigneDocumentVenteBean extends CrudBean<LigneDocumentVente, Long> {

    private final transient LigneDocumentVenteService ligneDocumentVenteService;
    private final transient DocumentVenteService documentVenteService;
    private final transient ArticleService articleService;
    private final transient TaxeService taxeService;
    private final transient DepotService depotService;
    private final transient UtilisateurService utilisateurService;

    public LigneDocumentVenteBean(LigneDocumentVenteService ligneDocumentVenteService, DocumentVenteService documentVenteService, ArticleService articleService, TaxeService taxeService, DepotService depotService, UtilisateurService utilisateurService) {
        super(ligneDocumentVenteService);
        this.ligneDocumentVenteService = ligneDocumentVenteService;
        this.documentVenteService = documentVenteService;
        this.articleService = articleService;
        this.taxeService = taxeService;
        this.depotService = depotService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected LigneDocumentVente creer() { return new LigneDocumentVente(); }

    public List<DocumentVente> completerDocumentVente(String requete) {
        return documentVenteService.suggestions(requete);
    }

    public List<Article> completerArticle(String requete) {
        return articleService.suggestions(requete);
    }

    public List<Taxe> completerTaxe(String requete) {
        return taxeService.suggestions(requete);
    }

    public List<Depot> completerDepot(String requete) {
        return depotService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }
}
