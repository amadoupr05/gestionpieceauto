package ci.globux.pieces.achat.depot;

import ci.globux.pieces.achat.entite.LigneCommandeAchat;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LigneCommandeAchatRepository extends JpaRepository<LigneCommandeAchat, Long>, JpaSpecificationExecutor<LigneCommandeAchat> {
    List<LigneCommandeAchat> findByCommandeAchat_IdOrderByIdAsc(Long commandeAchatId);

    /** Lignes de toutes les commandes rattachées à un dossier d'importation (base de répartition des frais). */
    @Query("select l from LigneCommandeAchat l where l.commandeAchat.dossierImport.id = :dossier")
    List<LigneCommandeAchat> duDossier(@Param("dossier") Long dossier);
}
