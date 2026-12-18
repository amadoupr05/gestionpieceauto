package ci.globux.pieces.vente.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Magasin;
import ci.globux.pieces.referentiel.entite.Utilisateur;
import ci.globux.pieces.referentiel.service.MagasinService;
import ci.globux.pieces.referentiel.service.UtilisateurService;
import ci.globux.pieces.tiers.entite.Client;
import ci.globux.pieces.tiers.entite.VehiculeClient;
import ci.globux.pieces.tiers.service.ClientService;
import ci.globux.pieces.tiers.service.VehiculeClientService;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Devis, commandes et factures — page /vente/document_vente.xhtml */
@Component("documentVenteBean")
@ViewScoped
public class DocumentVenteBean extends CrudBean<DocumentVente, Long> {

    private final transient DocumentVenteService documentVenteService;
    private final transient MagasinService magasinService;
    private final transient ClientService clientService;
    private final transient VehiculeClientService vehiculeClientService;
    private final transient UtilisateurService utilisateurService;

    public DocumentVenteBean(DocumentVenteService documentVenteService, MagasinService magasinService, ClientService clientService, VehiculeClientService vehiculeClientService, UtilisateurService utilisateurService) {
        super(documentVenteService);
        this.documentVenteService = documentVenteService;
        this.magasinService = magasinService;
        this.clientService = clientService;
        this.vehiculeClientService = vehiculeClientService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    protected DocumentVente creer() { return new DocumentVente(); }

    public List<Magasin> completerMagasin(String requete) {
        return magasinService.suggestions(requete);
    }

    public List<Client> completerClient(String requete) {
        return clientService.suggestions(requete);
    }

    public List<VehiculeClient> completerVehiculeClient(String requete) {
        return vehiculeClientService.suggestions(requete);
    }

    public List<Utilisateur> completerUtilisateur(String requete) {
        return utilisateurService.suggestions(requete);
    }

    public List<DocumentVente> completerDocumentVente(String requete) {
        return documentVenteService.suggestions(requete);
    }

    public List<String> getValeursType() { return DocumentVente.VALEURS_TYPE; }

    public List<String> getValeursStatut() { return DocumentVente.VALEURS_STATUT; }

    public List<String> getValeursFneStatut() { return DocumentVente.VALEURS_FNE_STATUT; }
}
