package ci.globux.pieces.commun;

import jakarta.el.ValueExpression;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

/**
 * Convertisseur JSF universel pour les entités (listes et auto-complétion) :
 * l'entité est transmise par son identifiant, puis rechargée depuis la base.
 * Utilisation : converter="#{entiteConverter}".
 */
@Component("entiteConverter")
public class EntiteConverter implements Converter<Object> {

    @PersistenceContext
    private EntityManager em;

    @Override
    public String getAsString(FacesContext contexte, UIComponent composant, Object valeur) {
        if (valeur == null) {
            return "";
        }
        if (valeur instanceof Identifiable<?> entite) {
            return entite.getId() == null ? "" : String.valueOf(entite.getId());
        }
        return valeur.toString();
    }

    @Override
    public Object getAsObject(FacesContext contexte, UIComponent composant, String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        ValueExpression expression = composant.getValueExpression("value");
        Class<?> type = expression.getType(contexte.getELContext());
        Class<?> typeId = em.getMetamodel().entity(type).getIdType().getJavaType();
        Object id = Long.class.equals(typeId) ? Long.valueOf(valeur) : valeur;
        Object entite = em.find(type, id);
        if (entite == null) {
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Élément introuvable : " + valeur, null));
        }
        return entite;
    }
}
