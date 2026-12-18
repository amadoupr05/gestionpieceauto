package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.commun.FichierService;
import ci.globux.pieces.commun.Messages;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.referentiel.entite.Societe;
import ci.globux.pieces.referentiel.service.DeviseService;
import ci.globux.pieces.referentiel.service.SocieteService;
import jakarta.faces.view.ViewScoped;
import java.io.InputStream;
import java.util.List;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Sociétés — page /referentiel/societe.xhtml */
@Component("societeBean")
@ViewScoped
public class SocieteBean extends CrudBean<Societe, Long> {

    private final transient SocieteService societeService;
    private final transient DeviseService deviseService;
    private final transient FichierService fichierService;

    public SocieteBean(SocieteService societeService, DeviseService deviseService, FichierService fichierService) {
        super(societeService);
        this.societeService = societeService;
        this.deviseService = deviseService;
        this.fichierService = fichierService;
    }

    @Override
    protected Societe creer() { return new Societe(); }

    public List<Devise> completerDevise(String requete) {
        return deviseService.suggestions(requete);
    }

    public List<String> getValeursRegimeFiscal() { return Societe.VALEURS_REGIME_FISCAL; }

    /** Chargement de l'image « Logo » (p:fileUpload) : le fichier est enregistré, l'entité garde son nom. */
    public void televerserLogo(FileUploadEvent evenement) {
        UploadedFile fichier = evenement.getFile();
        try (InputStream contenu = fichier.getInputStream()) {
            getSelection().setLogo(fichierService.enregistrerImage("logo", fichier.getFileName(), contenu, fichier.getSize()));
            Messages.info("Image chargée. Cliquez sur « Enregistrer » pour valider.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void retirerLogo() {
        getSelection().setLogo(null);
    }
}
