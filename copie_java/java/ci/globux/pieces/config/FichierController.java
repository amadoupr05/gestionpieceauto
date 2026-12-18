package ci.globux.pieces.config;

import ci.globux.pieces.commun.FichierService;
import java.time.Duration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Affiche les images enregistrées : GET /fichiers/images/{nom} (utilisateur connecté). */
@RestController
public class FichierController {

    private final FichierService fichiers;

    public FichierController(FichierService fichiers) {
        this.fichiers = fichiers;
    }

    @GetMapping("/fichiers/images/{nom:.+}")
    public ResponseEntity<Resource> image(@PathVariable("nom") String nom) {
        return fichiers.trouverImage(nom)
                .map(chemin -> ResponseEntity.ok()
                        .contentType(MediaTypeFactory.getMediaType(chemin.getFileName().toString())
                                .orElse(MediaType.APPLICATION_OCTET_STREAM))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(30)))
                        .body((Resource) new FileSystemResource(chemin)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
