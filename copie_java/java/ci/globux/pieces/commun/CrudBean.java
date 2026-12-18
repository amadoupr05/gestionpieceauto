package ci.globux.pieces.commun;

import jakarta.annotation.PostConstruct;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import org.primefaces.PrimeFaces;
import org.primefaces.model.LazyDataModel;

/**
 * Bean de page générique (rôle du ManagedBean JSF) : liste paginée, recherche, création, modification, suppression.
 * Aucune règle métier ici : tout passe par le service.
 */
public abstract class CrudBean<T extends Identifiable<ID>, ID> implements Serializable {

    protected final transient CrudService<T, ID> service;
    private String recherche;
    private T selection;
    private LazyDataModel<T> modele;

    protected CrudBean(CrudService<T, ID> service) {
        this.service = service;
    }

    @PostConstruct
    public void initialiser() {
        modele = new ModeleParesseux<>(service, this::getRecherche);
        selection = creer();
    }

    /** Nouvelle instance vide de l'entité (valeurs par défaut comprises). */
    protected abstract T creer();

    /** Enregistrement effectif ; redéfinissable (ex. chiffrement du mot de passe). */
    protected T sauvegarder(T entite) {
        return service.enregistrer(entite);
    }

    public void nouveau() {
        selection = creer();
    }

    public void editer(T entite) {
        selection = service.trouver(entite.getId()).orElse(entite);
    }

    public void enregistrer() {
        try {
            selection = sauvegarder(selection);
            Messages.info("Enregistrement effectué.");
            PrimeFaces.current().ajax().addCallbackParam("succes", true);
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    public void supprimer(T entite) {
        try {
            service.supprimer(entite);
            Messages.info("Suppression effectuée.");
        } catch (Exception e) {
            Messages.erreur(Messages.cause(e));
        }
    }

    /** Revient à la première page du tableau après une nouvelle recherche. */
    public void reinitialiserTable() {
        UIComponent table = FacesContext.getCurrentInstance().getViewRoot().findComponent("f:tbl");
        if (table instanceof UIData donnees) {
            donnees.setFirst(0);
        }
    }

    public boolean isCreable() { return true; }
    public boolean isModifiable() { return true; }
    public boolean isSupprimable() { return true; }

    public String getRecherche() { return recherche; }
    public void setRecherche(String recherche) { this.recherche = recherche; }
    public T getSelection() { return selection; }
    public void setSelection(T selection) { this.selection = selection; }
    public LazyDataModel<T> getModele() { return modele; }
}
