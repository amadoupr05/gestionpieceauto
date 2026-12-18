package ci.globux.pieces.caisse.web;

import ci.globux.pieces.caisse.entite.ModePaiement;
import ci.globux.pieces.caisse.service.ModePaiementService;
import ci.globux.pieces.commun.CrudBean;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Modes de paiement — page /caisse/mode_paiement.xhtml */
@Component("modePaiementBean")
@ViewScoped
public class ModePaiementBean extends CrudBean<ModePaiement, Long> {

    private final transient ModePaiementService modePaiementService;

    public ModePaiementBean(ModePaiementService modePaiementService) {
        super(modePaiementService);
        this.modePaiementService = modePaiementService;
    }

    @Override
    protected ModePaiement creer() { return new ModePaiement(); }

}
