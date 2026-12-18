package ci.globux.pieces.commun;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/** Messages affichés à l'utilisateur (p:growl) et traduction des erreurs techniques en français. */
public final class Messages {

    private Messages() {
    }

    public static void info(String texte) {
        ajouter(FacesMessage.SEVERITY_INFO, texte);
    }

    public static void erreur(String texte) {
        ajouter(FacesMessage.SEVERITY_ERROR, texte);
    }

    private static void ajouter(FacesMessage.Severity gravite, String texte) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(gravite, texte, null));
    }

    /** Message compréhensible à partir d'une exception (règle métier, contrainte ou trigger PostgreSQL). */
    public static String cause(Throwable erreur) {
        if (erreur instanceof ObjectOptimisticLockingFailureException) {
            return "Cet enregistrement a été modifié par un autre utilisateur. Rechargez la page puis recommencez.";
        }
        Throwable t = erreur;
        while (t.getCause() != null && t.getCause() != t) {
            if (t instanceof RegleMetierException) {
                return t.getMessage();
            }
            t = t.getCause();
        }
        String m = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
        if (m.contains("duplicate key")) {
            return "Cette valeur existe déjà (doublon).";
        }
        if (m.contains("violates foreign key")) {
            return "Opération impossible : cet enregistrement est lié à d'autres données.";
        }
        if (m.contains("violates not-null")) {
            return "Un champ obligatoire n'est pas renseigné.";
        }
        if (m.contains("violates check constraint")) {
            return "Une valeur saisie n'est pas autorisée.";
        }
        String premiereLigne = m.split("\n")[0];
        return premiereLigne.replaceFirst("^ERROR: |^ERREUR: ", "");
    }
}
