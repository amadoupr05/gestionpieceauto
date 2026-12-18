package ci.globux.pieces.impression;

import ci.globux.pieces.achat.depot.CommandeAchatRepository;
import ci.globux.pieces.achat.depot.LigneCommandeAchatRepository;
import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import ci.globux.pieces.achat.service.CommandeAchatSaisieService;
import ci.globux.pieces.commun.QrDocumentService;
import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Societe;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/** Données de l'impression d'un bon de commande fournisseur : /impression/commande_achat.xhtml?id=… */
@Component("impressionAchatBean")
@RequestScope
public class ImpressionAchatBean {

    private final CommandeAchatRepository commandes;
    private final LigneCommandeAchatRepository lignesRepo;
    private final SocieteCourante societeCourante;
    private final QrDocumentService qr;

    private CommandeAchat commande;
    private List<LigneCommandeAchat> lignes = List.of();
    private Societe societe;
    private boolean impressionAuto;

    public ImpressionAchatBean(CommandeAchatRepository commandes, LigneCommandeAchatRepository lignesRepo,
                               SocieteCourante societeCourante, QrDocumentService qr) {
        this.commandes = commandes;
        this.lignesRepo = lignesRepo;
        this.societeCourante = societeCourante;
        this.qr = qr;
    }

    @PostConstruct
    public void charger() {
        Map<String, String> p = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        societe = societeCourante.societe().orElse(null);
        impressionAuto = "1".equals(p.get("auto"));
        String id = p.get("id");
        if (id != null && id.matches("\\d{1,18}")) {
            commandes.findById(Long.valueOf(id)).ifPresent(c -> {
                commande = c;
                lignes = lignesRepo.findByCommandeAchat_IdOrderByIdAsc(c.getId());
            });
        }
    }

    public BigDecimal montant(LigneCommandeAchat l) {
        return CommandeAchatSaisieService.montant(l);
    }

    public String qrSvg(int px) {
        return qr.svgAchat(commande, px);
    }

    public CommandeAchat getCommande() { return commande; }
    public List<LigneCommandeAchat> getLignes() { return lignes; }
    public Societe getSociete() { return societe; }
    public boolean isImpressionAuto() { return impressionAuto; }
}
