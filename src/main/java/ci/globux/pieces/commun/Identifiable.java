package ci.globux.pieces.commun;

import java.io.Serializable;

/** Contrat commun à toutes les entités : un identifiant et un libellé lisible pour les listes. */
public interface Identifiable<ID> extends Serializable {

    ID getId();

    /** Texte affiché dans les listes déroulantes et les tableaux. */
    String getLibelleAffichage();
}
