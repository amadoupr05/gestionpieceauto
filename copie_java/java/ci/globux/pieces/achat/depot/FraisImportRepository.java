package ci.globux.pieces.achat.depot;

import ci.globux.pieces.achat.entite.FraisImport;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FraisImportRepository extends JpaRepository<FraisImport, Long>, JpaSpecificationExecutor<FraisImport> {
    @Query("select coalesce(sum(f.montantXof), 0) from FraisImport f where f.dossierImport.id = :dossier")
    BigDecimal totalFrais(@Param("dossier") Long dossier);
}
