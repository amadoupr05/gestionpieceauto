package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.PrixArticle;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PrixArticleRepository extends JpaRepository<PrixArticle, Long>, JpaSpecificationExecutor<PrixArticle> {
    /** Prix en vigueur à une date pour une catégorie de prix (le plus récent d'abord). */
    @Query("select p from PrixArticle p where p.article.id = :article and p.categoriePrix.id = :categorie "
            + "and p.dateDebut <= :jour and (p.dateFin is null or p.dateFin >= :jour) order by p.dateDebut desc")
    List<PrixArticle> prixValides(@Param("article") Long article, @Param("categorie") Long categorie,
                                  @Param("jour") LocalDate jour);
}
