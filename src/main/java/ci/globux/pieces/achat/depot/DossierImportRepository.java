package ci.globux.pieces.achat.depot;

import ci.globux.pieces.achat.entite.DossierImport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DossierImportRepository extends JpaRepository<DossierImport, Long>, JpaSpecificationExecutor<DossierImport> {
}
