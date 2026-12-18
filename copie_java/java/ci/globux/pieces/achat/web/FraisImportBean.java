package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.achat.entite.FraisImport;
import ci.globux.pieces.achat.service.DossierImportService;
import ci.globux.pieces.achat.service.FraisImportService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.tiers.entite.Fournisseur;
import ci.globux.pieces.tiers.service.FournisseurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Frais d'importation — page /achat/frais_import.xhtml */
@Component("fraisImportBean")
@ViewScoped
public class FraisImportBean extends CrudBean<FraisImport, Long> {

    private final transient FraisImportService fraisImportService;
    private final transient DossierImportService dossierImportService;
    private final transient FournisseurService fournisseurService;

    public FraisImportBean(FraisImportService fraisImportService, DossierImportService dossierImportService, FournisseurService fournisseurService) {
        super(fraisImportService);
        this.fraisImportService = fraisImportService;
        this.dossierImportService = dossierImportService;
        this.fournisseurService = fournisseurService;
    }

    @Override
    protected FraisImport creer() { return new FraisImport(); }

    public List<DossierImport> completerDossierImport(String requete) {
        return dossierImportService.suggestions(requete);
    }

    public List<Fournisseur> completerFournisseur(String requete) {
        return fournisseurService.suggestions(requete);
    }

    public List<String> getValeursType() { return FraisImport.VALEURS_TYPE; }
}
