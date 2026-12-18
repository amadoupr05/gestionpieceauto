package ci.globux.pieces.referentiel.web;

import ci.globux.pieces.commun.CrudBean;
import ci.globux.pieces.referentiel.entite.Taxe;
import ci.globux.pieces.referentiel.service.TaxeService;
import jakarta.faces.view.ViewScoped;
import java.util.List;
import org.springframework.stereotype.Component;

/** Bean de page JSF (équivalent du ManagedBean) : Taxes — page /referentiel/taxe.xhtml */
@Component("taxeBean")
@ViewScoped
public class TaxeBean extends CrudBean<Taxe, Long> {

    private final transient TaxeService taxeService;

    public TaxeBean(TaxeService taxeService) {
        super(taxeService);
        this.taxeService = taxeService;
    }

    @Override
    protected Taxe creer() { return new Taxe(); }

}
