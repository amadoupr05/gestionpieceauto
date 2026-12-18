package ci.globux.pieces.vente.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.vente.entite.AffectationReglement;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.entite.Reglement;
import ci.globux.pieces.vente.service.AffectationReglementService;
import ci.globux.pieces.vente.service.DocumentVenteService;
import ci.globux.pieces.vente.service.ReglementService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Affectations des règlements — page /vente/affectation_reglement.xhtml */
@Component("affectationReglementBean")
@ViewScoped
public class AffectationReglementBean extends CrudBean<AffectationReglement, Long> {

    private final transient AffectationReglementService affectationReglementService;
    private final transient ReglementService reglementService;
    private final transient DocumentVenteService documentVenteService;

    public AffectationReglementBean(AffectationReglementService affectationReglementService, ReglementService reglementService, DocumentVenteService documentVenteService) {
        super(affectationReglementService);
        this.affectationReglementService = affectationReglementService;
        this.reglementService = reglementService;
        this.documentVenteService = documentVenteService;
    }

    @Override
    protected AffectationReglement creer() { return new AffectationReglement(); }

    public List<Reglement> completerReglement(String requete) {
        return reglementService.suggestions(requete);
    }

    public List<DocumentVente> completerDocumentVente(String requete) {
        return documentVenteService.suggestions(requete);
    }
}
