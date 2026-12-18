package ci.globux.pieces.commun;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Enregistrement des images (logo de la société, photos des articles) dans le dossier app.fichiers.dossier.
 * La base ne conserve que le nom du fichier, par exemple « logo-3f2a…c9.png ».
 */
@Service
public class FichierService {

    public static final long TAILLE_MAX = 2L * 1024 * 1024;   // 2 Mo
    private static final Set<String> EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif");
    private static final Pattern NOM_VALIDE =
            Pattern.compile("[a-z_]+-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(png|jpg|jpeg|gif)");

    private final Path dossierImages;

    public FichierService(@Value("${app.fichiers.dossier}") String dossier) throws IOException {
        this.dossierImages = Paths.get(dossier, "images").toAbsolutePath().normalize();
        Files.createDirectories(dossierImages);
    }

    /**
     * Vérifie puis enregistre une image ; renvoie le nom du fichier à stocker dans l'entité.
     *
     * @param prefixe     préfixe du nom (ex. « logo », « photo »)
     * @param nomOriginal nom du fichier envoyé par l'utilisateur
     */
    public String enregistrerImage(String prefixe, String nomOriginal, InputStream contenu, long taille) throws IOException {
        String extension = extension(nomOriginal);
        if (!EXTENSIONS.contains(extension)) {
            throw new RegleMetierException("Format non accepté. Formats autorisés : PNG, JPG, GIF.");
        }
        if (taille > TAILLE_MAX) {
            throw new RegleMetierException("L'image dépasse la taille maximale de 2 Mo.");
        }
        byte[] octets = contenu.readNBytes((int) TAILLE_MAX + 1);
        if (octets.length > TAILLE_MAX) {
            throw new RegleMetierException("L'image dépasse la taille maximale de 2 Mo.");
        }
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(octets));
        if (image == null) {
            throw new RegleMetierException("Le fichier envoyé n'est pas une image valide.");
        }
        String nom = prefixe.toLowerCase(Locale.ROOT) + "-" + UUID.randomUUID() + "." + extension;
        Files.write(dossierImages.resolve(nom), octets);
        return nom;
    }

    /** Chemin d'une image enregistrée ; vide si le nom est invalide ou si le fichier n'existe pas. */
    public Optional<Path> trouverImage(String nom) {
        if (nom == null || !NOM_VALIDE.matcher(nom).matches()) {
            return Optional.empty();
        }
        Path chemin = dossierImages.resolve(nom).normalize();
        if (!chemin.startsWith(dossierImages) || !Files.isRegularFile(chemin)) {
            return Optional.empty();
        }
        return Optional.of(chemin);
    }

    private static String extension(String nom) {
        if (nom == null || nom.lastIndexOf('.') < 0) {
            return "";
        }
        return nom.substring(nom.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
