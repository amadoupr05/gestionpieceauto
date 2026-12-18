package ci.globux.pieces.impression;

import ci.globux.pieces.commun.NombreEnLettres;
import ci.globux.pieces.commun.QrDocumentService;
import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Societe;
import ci.globux.pieces.vente.depot.DocumentVenteRepository;
import ci.globux.pieces.vente.depot.LigneDocumentVenteRepository;
import ci.globux.pieces.vente.entite.AffectationReglement;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteSaisieService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * Données des pages d'impression d'un document de vente :
 * /impression/document_vente.xhtml?id=… (A4) et /impression/ticket.xhtml?id=… (ticket de caisse 80 mm).
 */
@Component("impressionVenteBean")
@RequestScope
public class ImpressionVenteBean {

    private static final Map<String, String> TITRES = Map.of(
            "DEVIS", "DEVIS", "COMMANDE", "BON DE COMMANDE CLIENT", "BON_LIVRAISON", "BON DE LIVRAISON",
            "FACTURE", "FACTURE", "AVOIR", "FACTURE D'AVOIR", "TICKET", "TICKET DE CAISSE");

    private final DocumentVenteRepository documents;
    private final LigneDocumentVenteRepository lignesRepo;
    private final DocumentVenteSaisieService saisie;
    private final SocieteCourante societeCourante;
    private final QrDocumentService qr;

    private DocumentVente document;
    private List<LigneDocumentVente> lignes = List.of();
    private List<AffectationReglement> reglements = List.of();
    private Societe societe;
    private BigDecimal recu;
    private BigDecimal rendu;
    private boolean impressionAuto;

    public ImpressionVenteBean(DocumentVenteRepository documents, LigneDocumentVenteRepository lignesRepo,
                               DocumentVenteSaisieService saisie, SocieteCourante societeCourante,
                               QrDocumentService qr) {
        this.documents = documents;
        this.lignesRepo = lignesRepo;
        this.saisie = saisie;
        this.societeCourante = societeCourante;
        this.qr = qr;
    }

    @PostConstruct
    public void charger() {
        Map<String, String> p = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        societe = societeCourante.societe().orElse(null);
        recu = chiffres(p.get("recu"));
        rendu = chiffres(p.get("rendu"));
        impressionAuto = "1".equals(p.get("auto"));
        String id = p.get("id");
        if (id != null && id.matches("\\d{1,18}")) {
            documents.findById(Long.valueOf(id)).ifPresent(d -> {
                document = d;
                lignes = lignesRepo.findByDocumentVente_IdOrderByIdAsc(d.getId());
                reglements = saisie.reglementsDe(d);
            });
        }
    }

    private static BigDecimal chiffres(String v) {
        return v != null && v.matches("\\d{1,12}") ? new BigDecimal(v) : null;
    }

    public BigDecimal montant(LigneDocumentVente l) {
        return DocumentVenteSaisieService.montantHt(l);
    }

    public String getTitre() {
        return document == null ? "" : TITRES.getOrDefault(document.getType(), document.getType());
    }

    public String getMontantEnLettres() {
        return document == null ? "" : NombreEnLettres.francsCfa(document.getTotalTtc());
    }

    public BigDecimal getResteDu() {
        if (document == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal ttc = document.getTotalTtc() == null ? BigDecimal.ZERO : document.getTotalTtc();
        BigDecimal regle = document.getMontantRegle() == null ? BigDecimal.ZERO : document.getMontantRegle();
        return ttc.subtract(regle);
    }

    /** QR code de vérification (SVG) ; taille en pixels écran. */
    public String qrSvg(int px) {
        return qr.svgVente(document, px);
    }

    /** QR code FNE fourni par la DGI, s'il a été enregistré sur la facture. */
    public String qrFneSvg(int px) {
        return document == null ? "" : qr.svgTexte(document.getFneQrCode(), px);
    }

    public DocumentVente getDocument() { return document; }
    public List<LigneDocumentVente> getLignes() { return lignes; }
    public List<AffectationReglement> getReglements() { return reglements; }
    public Societe getSociete() { return societe; }
    public BigDecimal getRecu() { return recu; }
    public BigDecimal getRendu() { return rendu; }
    public boolean isImpressionAuto() { return impressionAuto; }
}
