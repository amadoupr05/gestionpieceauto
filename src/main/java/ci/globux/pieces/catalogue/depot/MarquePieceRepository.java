package ci.globux.pieces.catalogue.depot;

import ci.globux.pieces.catalogue.entite.MarquePiece;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MarquePieceRepository extends JpaRepository<MarquePiece, Long>, JpaSpecificationExecutor<MarquePiece> {
}
