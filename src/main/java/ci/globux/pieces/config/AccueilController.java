package ci.globux.pieces.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Redirige la racine du site vers le tableau de bord JSF. */
@Controller
public class AccueilController {

    @GetMapping("/")
    public String accueil() {
        return "redirect:/index.xhtml";
    }
}
