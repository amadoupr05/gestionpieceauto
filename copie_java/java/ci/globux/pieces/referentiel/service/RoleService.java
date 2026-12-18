package ci.globux.pieces.referentiel.service;

import ci.globux.pieces.commun.CrudService;
import ci.globux.pieces.referentiel.depot.RoleRepository;
import ci.globux.pieces.referentiel.entite.Role;
import java.util.List;
import org.springframework.stereotype.Service;

/** Service métier : Rôles. Ajoutez ici les règles de gestion propres à cette entité (méthode valider). */
@Service
public class RoleService extends CrudService<Role, Long> {

    public RoleService(RoleRepository repository) {
        super(repository, repository, "id", List.of("code", "libelle"));
    }
}
