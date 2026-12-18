package ci.globux.pieces.catalogue.web;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.catalogue.entite.Famille;
import ci.globux.pieces.catalogue.entite.MarquePiece;
import ci.globux.pieces.catalogue.service.ArticleService;
import ci.globux.pieces.catalogue.service.FamilleService;
import ci.globux.pieces.catalogue.service.MarquePieceService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.FichierService;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Taxe;
import ci.globux.pieces.referentiel.service.TaxeService;
import jakarta.faces.view.ViewScoped;
import java.io.InputStream;
import java.util.List;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Articles — page /catalogue/article.xhtml */
@Component("articleBean")
@ViewScoped
public class ArticleBean extends CrudBean<Article, Long> {

    private final transient ArticleService articleService;
    private final transient FamilleService familleService;
    private final transient MarquePieceService marquePieceService;
    private final transient TaxeService taxeService;
    private final transient FichierService fichierService;

    public ArticleBean(ArticleService articleService, FamilleService familleService, MarquePieceService marquePieceService, TaxeService taxeService, FichierService fichierService) {
        super(articleService);
        this.articleService = articleService;
        this.familleService = familleService;
        this.marquePieceService = marquePieceService;
        this.taxeService = taxeService;
        this.fichierService = fichierService;
    }

    @Override
    protected Article creer() { return new Article(); }

    public List<Famille> completerFamille(String requete) {
        return familleService.suggestions(requete);
    }

    public List<MarquePiece> completerMarquePiece(String requete) {
        return marquePieceService.suggestions(requete);
    }

    public List<Taxe> completerTaxe(String requete) {
        return taxeService.suggestions(requete);
    }

    public List<String> getValeursEtat() { return Article.VALEURS_ETAT; }

    /** Chargement de l'image « Photo » (p:fileUpload) : le fichier est enregistré, l'entité garde son nom. */
    public void televerserPhoto(FileUploadEvent evenement) {
        UploadedFile fichier = evenement.getFile();
        try (InputStream contenu = fichier.getInputStream()) {
            getSelection().setPhoto(fichierService.enregistrerImage("photo", fichier.getFileName(), contenu, fichier.getSize()));
            Messages.info("Image chargée. Cliquez sur « Enregistrer » pour valider.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void retirerPhoto() {
        getSelection().setPhoto(null);
    }
}
