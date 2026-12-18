package ci.globux.pieces.commun;

import ci.globux.pieces.achat.entite.CommandeAchat;
import ci.globux.pieces.vente.entite.DocumentVente;
import ci.globux.pieces.vente.service.DocumentVenteSaisieService;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * QR codes des documents : un lien vers la page publique de vérification, signé (HMAC-SHA256) avec la clé
 * secrète du serveur. Toute modification du numéro ou du montant rend la signature invalide.
 */
@Service
public class QrDocumentService {

    private static final Logger LOG = LoggerFactory.getLogger(QrDocumentService.class);
    public static final String CODE_BON_COMMANDE = "BC";
    private static final String SECRET_PAR_DEFAUT = "changez-ce-secret";

    private final String urlPublique;
    private final String secret;

    public QrDocumentService(@Value("${app.url-publique}") String urlPublique, @Value("${app.qr.secret}") String secret) {
        this.urlPublique = urlPublique.endsWith("/") ? urlPublique.substring(0, urlPublique.length() - 1) : urlPublique;
        this.secret = secret;
    }

    @PostConstruct
    void verifierConfiguration() {
        if (SECRET_PAR_DEFAUT.equals(secret) || secret.length() < 16) {
            LOG.warn("Clé QR_SECRET absente ou trop courte : définissez une valeur longue et secrète en production "
                    + "(sinon les QR codes des documents peuvent être falsifiés).");
        }
    }

    // ------------------------------------------------------------------ signature

    /** Signature courte (16 caractères) du type, du numéro et du montant. */
    public String signature(String code, String numero, String montant) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] h = mac.doFinal((code + "|" + numero + "|" + montant).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(h, 12));
        } catch (Exception e) {
            throw new IllegalStateException("Signature impossible", e);
        }
    }

    public boolean signatureValide(String code, String numero, String montant, String signatureRecue) {
        if (signatureRecue == null) {
            return false;
        }
        byte[] attendue = signature(code, numero, montant).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(attendue, signatureRecue.getBytes(StandardCharsets.US_ASCII));
    }

    public static String montantVente(DocumentVente d) {
        return (d.getTotalTtc() == null ? BigDecimal.ZERO : d.getTotalTtc()).setScale(0, RoundingMode.HALF_UP).toPlainString();
    }

    public static String montantAchat(CommandeAchat c) {
        return (c.getTotalDevise() == null ? BigDecimal.ZERO : c.getTotalDevise()).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String codeVente(DocumentVente d) {
        return DocumentVenteSaisieService.PREFIXES.getOrDefault(d.getType(), "DOC");
    }

    // ------------------------------------------------------------------ liens et images

    private String lien(String code, String numero, String montant) {
        return urlPublique + "/verification.xhtml?t=" + code + "&n=" + URLEncoder.encode(numero, StandardCharsets.UTF_8)
                + "&s=" + signature(code, numero, montant);
    }

    public String lienVente(DocumentVente d) {
        return lien(codeVente(d), d.getNumero(), montantVente(d));
    }

    public String lienAchat(CommandeAchat c) {
        return lien(CODE_BON_COMMANDE, c.getNumero(), montantAchat(c));
    }

    public String svgVente(DocumentVente d, int px) {
        return d == null || d.getNumero() == null ? "" : QrCode.encoder(lienVente(d)).svg(px);
    }

    public String svgAchat(CommandeAchat c, int px) {
        return c == null || c.getNumero() == null ? "" : QrCode.encoder(lienAchat(c)).svg(px);
    }

    /** QR code du texte fourni par la DGI pour la facture normalisée (FNE), s'il existe. */
    public String svgTexte(String texte, int px) {
        return texte == null || texte.isBlank() ? "" : QrCode.encoder(texte).svg(px);
    }
}
