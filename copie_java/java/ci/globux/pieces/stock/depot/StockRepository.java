package ci.globux.pieces.stock.depot;

import ci.globux.pieces.stock.entite.Stock;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockRepository extends JpaRepository<Stock, Long>, JpaSpecificationExecutor<Stock> {
    /** Quantité en stock d'un article dans un dépôt (tous emplacements). */
    @Query("select coalesce(sum(s.quantite), 0) from Stock s where s.article.id = :article and s.depot.id = :depot")
    BigDecimal quantiteEnStock(@Param("article") Long article, @Param("depot") Long depot);

    /** Quantité d'un article dans un dépôt, à un emplacement précis. */
    @Query("select coalesce(sum(s.quantite), 0) from Stock s where s.article.id = :article and s.depot.id = :depot"
            + " and s.emplacement.id = :emplacement")
    BigDecimal quantiteALEmplacement(@Param("article") Long article, @Param("depot") Long depot,
                                     @Param("emplacement") Long emplacement);

    /** Quantité d'un article dans un dépôt, hors emplacement (emplacement non renseigné). */
    @Query("select coalesce(sum(s.quantite), 0) from Stock s where s.article.id = :article and s.depot.id = :depot"
            + " and s.emplacement is null")
    BigDecimal quantiteSansEmplacement(@Param("article") Long article, @Param("depot") Long depot);

    /** Lignes de stock d'un dépôt (pour préparer un inventaire). */
    List<Stock> findByDepot_IdOrderByArticle_DesignationAsc(Long depotId);
}
