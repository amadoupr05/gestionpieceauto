package ci.globux.pieces.achat.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.tiers.entite.Fournisseur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Frais d'importation — table <code>frais_import</code>. */
@Entity
@Table(name = "frais_import")
@DynamicInsert
public class FraisImport extends EntiteBase {
    public static final List<String> VALEURS_TYPE = List.of("FRET", "ASSURANCE", "DROITS_DOUANE", "TVA_IMPORT", "TRANSIT", "MANUTENTION", "TRANSPORT", "AUTRE");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "dossier_import_id", nullable = false)
    private DossierImport dossierImport;

    @Column(name = "type", nullable = false, length = 15)
    private String type;

    @Column(name = "montant_xof", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantXof;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @Column(name = "piece_justificative", length = 255)
    private String pieceJustificative;

    public DossierImport getDossierImport() { return dossierImport; }
    public void setDossierImport(DossierImport dossierImport) { this.dossierImport = dossierImport; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getMontantXof() { return montantXof; }
    public void setMontantXof(BigDecimal montantXof) { this.montantXof = montantXof; }

    public Fournisseur getFournisseur() { return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) { this.fournisseur = fournisseur; }

    public String getPieceJustificative() { return pieceJustificative; }
    public void setPieceJustificative(String pieceJustificative) { this.pieceJustificative = pieceJustificative; }

    @Override
    public String getLibelleAffichage() {
        return type + " — " + montantXof;
    }
}
