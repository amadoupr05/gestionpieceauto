package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.ReferenceArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReferenceArticleRepository extends JpaRepository<ReferenceArticle, Long>, JpaSpecificationExecutor<ReferenceArticle> {
}
