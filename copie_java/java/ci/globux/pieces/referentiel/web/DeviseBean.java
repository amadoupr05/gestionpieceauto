package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Devise;
import ci.globux.pieces.referentiel.service.DeviseService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Devises — page /referentiel/devise.xhtml */
@Component("deviseBean")
@ViewScoped
public class DeviseBean extends CrudBean<Devise, String> {

    private final transient DeviseService deviseService;

    public DeviseBean(DeviseService deviseService) {
        super(deviseService);
        this.deviseService = deviseService;
    }

    @Override
    protected Devise creer() { return new Devise(); }

}
