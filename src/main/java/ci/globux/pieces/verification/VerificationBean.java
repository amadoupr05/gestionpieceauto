package ci.globux.pieces.verification;

import ci.globux.pieces.achat.depot.CommandeAchatRepository;
import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.commun.QrDocumentService;
import ci.globux.pieces.commun.SocieteCourante;
import ci.globux.pieces.referentiel.entite.Societe;
import ci.globux.pieces.vente.depot.DocumentVenteRepository;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteSaisieService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * Page publique /verification.xhtml?t=…&n=…&s=… ouverte en scannant le QR code d'un document.
 * Les détails ne sont affichés que si la signature est valide (pas de fuite d'informations sur un numéro deviné).
 */
@Component("verificationBean")
@RequestScope
public class VerificationBean {

    private static final Map<String, String> LIBELLES = Map.of(
            "DEV", "Devis", "CMD", "Bon de commande client", "BL", "Bon de livraison", "FAC", "Facture",
            "AV", "Facture d'avoir", "TK", "Ticket de caisse", QrDocumentService.CODE_BON_COMMANDE, "Bon de commande fournisseur");

    private final DocumentVenteRepository documents;
    private final CommandeAchatRepository commandes;
    private final QrDocumentService qr;
    private final SocieteCourante societeCourante;

    private boolean authentique;
    private String typeDocument;
    private String numero;
    private LocalDateTime date;
    private String montant;
    private String devise = "FCFA";
    private String statut;
    private String tiers;
    private Societe societe;

    public VerificationBean(DocumentVenteRepository documents, CommandeAchatRepository commandes,
                            QrDocumentService qr, SocieteCourante societeCourante) {
        this.documents = documents;
        this.commandes = commandes;
        this.qr = qr;
        this.societeCourante = societeCourante;
    }

    @PostConstruct
    public void verifier() {
        Map<String, String> p = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        societe = societeCourante.societe().orElse(null);
        String code = p.get("t");
        String n = p.get("n");
        String s = p.get("s");
        if (code == null || n == null || s == null || n.length() > 40 || !LIBELLES.containsKey(code)) {
            return;
        }
        if (QrDocumentService.CODE_BON_COMMANDE.equals(code)) {
            Optional<CommandeAchat> c = commandes.findByNumero(n);
            if (c.isPresent() && qr.signatureValide(code, n, QrDocumentService.montantAchat(c.get()), s)) {
                CommandeAchat cmd = c.get();
                remplir(code, cmd.getNumero(), cmd.getDateCommande() == null ? null : cmd.getDateCommande().atStartOfDay(),
                        QrDocumentService.montantAchat(cmd), cmd.getStatut(), cmd.getFournisseur().getNom());
                devise = cmd.getDevise() == null ? "" : cmd.getDevise().getCode();
            }
            return;
        }
        String type = DocumentVenteSaisieService.PREFIXES.entrySet().stream()
                .filter(e -> e.getValue().equals(code)).map(Map.Entry::getKey).findFirst().orElse(null);
        if (type == null) {
            return;
        }
        Optional<DocumentVente> d = documents.findByTypeAndNumero(type, n);
        if (d.isPresent() && qr.signatureValide(code, n, QrDocumentService.montantVente(d.get()), s)) {
            DocumentVente doc = d.get();
            remplir(code, doc.getNumero(), doc.getDateDocument(), QrDocumentService.montantVente(doc), doc.getStatut(),
                    doc.getClient() == null ? "Client comptoir" : masquer(doc.getClient().getNom()));
        }
    }

    private void remplir(String code, String num, LocalDateTime dt, String mt, String st, String t) {
        authentique = true;
        typeDocument = LIBELLES.get(code);
        numero = num;
        date = dt;
        montant = mt;
        statut = libelleStatut(st);
        tiers = t;
    }

    /** « Garage Yopougon » → « G***** Y******** » (protection des données personnelles). */
    static String masquer(String nom) {
        StringBuilder sb = new StringBuilder();
        for (String mot : nom.trim().split("\\s+")) {
            if (mot.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(mot.charAt(0)).append("*".repeat(Math.max(2, mot.length() - 1)));
        }
        return sb.toString();
    }

    private static String libelleStatut(String s) {
        if (s == null) {
            return "";
        }
        return switch (s) {
            case "BROUILLON" -> "Brouillon (non validé)";
            case "VALIDE" -> "Validé";
            case "PARTIEL" -> "Partiellement réglé";
            case "PAYE" -> "Réglé";
            case "ANNULE", "ANNULEE" -> "Annulé";
            case "ENVOYEE" -> "Envoyée au fournisseur";
            case "PARTIELLE" -> "Partiellement reçue";
            case "RECUE" -> "Reçue";
            default -> s;
        };
    }

    public boolean isAuthentique() { return authentique; }
    public String getTypeDocument() { return typeDocument; }
    public String getNumero() { return numero; }
    public LocalDateTime getDate() { return date; }
    public String getMontant() { return montant; }
    public String getDevise() { return devise; }
    public String getStatut() { return statut; }
    public String getTiers() { return tiers; }
    public Societe getSociete() { return societe; }
}
