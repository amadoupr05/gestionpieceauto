package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.UtilisateurRoleRepository;
import ci.globux.pieces.referentiel.entite.UtilisateurRole;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Rôles des utilisateurs. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class UtilisateurRoleService extends CrudService<UtilisateurRole, Long> {

    public UtilisateurRoleService(UtilisateurRoleRepository repository) {
        super(repository, repository, "id", List.of());
    }
}
