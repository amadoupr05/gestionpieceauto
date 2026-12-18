package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.DossierImport;
import ci.globux.pieces.achat.service.DossierImportService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Dossiers d'importation — page /achat/dossier_import.xhtml */
@Component("dossierImportBean")
@ViewScoped
public class DossierImportBean extends CrudBean<DossierImport, Long> {

    private final transient DossierImportService dossierImportService;

    public DossierImportBean(DossierImportService dossierImportService) {
        super(dossierImportService);
        this.dossierImportService = dossierImportService;
    }

    @Override
    protected DossierImport creer() { return new DossierImport(); }

    public List<String> getValeursCleRepartition() { return DossierImport.VALEURS_CLE_REPARTITION; }

    public List<String> getValeursStatut() { return DossierImport.VALEURS_STATUT; }
}
