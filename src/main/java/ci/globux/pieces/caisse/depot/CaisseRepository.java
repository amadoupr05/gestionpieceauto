package ci.globux.pieces.caisse.depot;

import ci.globux.pieces.caisse.entite.Caisse;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface CaisseRepository extends JpaRepository<Caisse, Long>, JpaSpecificationExecutor<Caisse> {
    /** Caisses actives sans session ouverte. */
    @Query("select c from Caisse c where c.actif = true and not exists "
            + "(select s from SessionCaisse s where s.caisse = c and s.statut = 'OUVERTE') order by c.nom")
    List<Caisse> disponibles();
}
