package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.MagasinService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Utilisateurs — page /referentiel/utilisateur.xhtml */
@Component("utilisateurBean")
@ViewScoped
public class UtilisateurBean extends CrudBean<Utilisateur, Long> {

    private final transient UtilisateurService utilisateurService;
    private final transient MagasinService magasinService;
    private String nouveauMotDePasse;

    public UtilisateurBean(UtilisateurService utilisateurService, MagasinService magasinService) {
        super(utilisateurService);
        this.utilisateurService = utilisateurService;
        this.magasinService = magasinService;
    }

    @Override
    protected Utilisateur creer() { return new Utilisateur(); }

    public List<Magasin> completerMagasin(String requete) {
        return magasinService.suggestions(requete);
    }

    public String getNouveauMotDePasse() { return nouveauMotDePasse; }
    public void setNouveauMotDePasse(String nouveauMotDePasse) { this.nouveauMotDePasse = nouveauMotDePasse; }

    @Override
    protected Utilisateur sauvegarder(Utilisateur utilisateur) {
        Utilisateur resultat = utilisateurService.enregistrer(utilisateur, nouveauMotDePasse);
        nouveauMotDePasse = null;
        return resultat;
    }
}
