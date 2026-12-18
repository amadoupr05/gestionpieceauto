package ci.globux.pieces.achat.web;

import ci.globux.pieces.achat.entite.FactureFournisseur;
import ci.globux.pieces.achat.service.FactureFournisseurService;
import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.tiers.entite.Fournisseur;
import ci.globux.pieces.tiers.service.FournisseurService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Factures fournisseurs — page /achat/facture_fournisseur.xhtml */
@Component("factureFournisseurBean")
@ViewScoped
public class FactureFournisseurBean extends CrudBean<FactureFournisseur, Long> {

    private final transient FactureFournisseurService factureFournisseurService;
    private final transient FournisseurService fournisseurService;

    public FactureFournisseurBean(FactureFournisseurService factureFournisseurService, FournisseurService fournisseurService) {
        super(factureFournisseurService);
        this.factureFournisseurService = factureFournisseurService;
        this.fournisseurService = fournisseurService;
    }

    @Override
    protected FactureFournisseur creer() { return new FactureFournisseur(); }

    public List<Fournisseur> completerFournisseur(String requete) {
        return fournisseurService.suggestions(requete);
    }

    public List<String> getValeursStatut() { return FactureFournisseur.VALEURS_STATUT; }
}
