package ci.globux.pieces.achat.depot;

import ci.globux.pieces.achat.entite.CommandeAchat;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommandeAchatRepository extends JpaRepository<CommandeAchat, Long>, JpaSpecificationExecutor<CommandeAchat> {
    Optional<CommandeAchat> findByNumero(String numero);

    /** Commandes envoyées ou partiellement reçues, filtrées par numéro ou fournisseur. */
    @Query("select c from CommandeAchat c where c.statut in ('ENVOYEE', 'PARTIELLE') and (lower(c.numero) like lower(concat('%', :q, '%')) "
            + "or lower(c.fournisseur.nom) like lower(concat('%', :q, '%'))) order by c.id desc")
    List<CommandeAchat> aReceptionner(@Param("q") String q, Pageable page);
}
