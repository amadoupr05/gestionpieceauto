package ci.globux.pieces.vente.depot;

import ci.globux.pieces.vente.entite.DocumentVente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DocumentVenteRepository extends JpaRepository<DocumentVente, Long>, JpaSpecificationExecutor<DocumentVente> {
    Optional<DocumentVente> findByTypeAndNumero(String type, String numero);
}
