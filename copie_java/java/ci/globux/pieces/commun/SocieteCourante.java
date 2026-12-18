package ci.globux.pieces.commun;

import ci.globux.pieces.referentiel.depot.SocieteRepository;
import ci.globux.pieces.referentiel.entite.Societe;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Société émettrice des documents (la première de la table societe). */
@Service
public class SocieteCourante {

    private final SocieteRepository societes;

    public SocieteCourante(SocieteRepository societes) {
        this.societes = societes;
    }

    @Transactional(readOnly = true)
    public Optional<Societe> societe() {
        return societes.findAll(Sort.by("id")).stream().findFirst();
    }
}
