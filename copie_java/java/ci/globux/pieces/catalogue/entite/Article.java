package ci.globux.pieces.catalogue.entite;

import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Taxe;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Articles — table <code>article</code>. */
@Entity
@Table(name = "article")
@DynamicInsert
public class Article extends EntiteBase {
    public static final List<String> VALEURS_ETAT = List.of("NEUF_ORIGINE", "NEUF_ADAPTABLE", "OCCASION", "RECONDITIONNE");

    @Column(name = "reference_interne", nullable = false, unique = true, length = 30)
    private String referenceInterne;

    @Column(name = "designation", nullable = false, length = 200)
    private String designation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "famille_id", nullable = false)
    private Famille famille;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "marque_piece_id")
    private MarquePiece marquePiece;

    @Column(name = "etat", nullable = false, length = 15)
    private String etat = "NEUF_ORIGINE";

    @Column(name = "unite", nullable = false, length = 10)
    private String unite = "PIECE";

    @Column(name = "code_barre", unique = true, length = 50)
    private String codeBarre;

    @Column(name = "cump", nullable = false, precision = 15, scale = 2, updatable = false)
    private BigDecimal cump = BigDecimal.ZERO;

    @Column(name = "prix_plancher", precision = 15, scale = 2)
    private BigDecimal prixPlancher;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "taxe_id")
    private Taxe taxe;

    @Column(name = "poids_kg", precision = 10, scale = 3)
    private BigDecimal poidsKg;

    @Column(name = "garantie_mois")
    private Integer garantieMois;

    @Column(name = "suivi_serie", nullable = false)
    private Boolean suiviSerie = Boolean.FALSE;

    @Column(name = "photo", length = 255)
    private String photo;

    @Column(name = "actif", nullable = false)
    private Boolean actif = Boolean.TRUE;

    public String getReferenceInterne() { return referenceInterne; }
    public void setReferenceInterne(String referenceInterne) { this.referenceInterne = referenceInterne; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public Famille getFamille() { return famille; }
    public void setFamille(Famille famille) { this.famille = famille; }

    public MarquePiece getMarquePiece() { return marquePiece; }
    public void setMarquePiece(MarquePiece marquePiece) { this.marquePiece = marquePiece; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public String getCodeBarre() { return codeBarre; }
    public void setCodeBarre(String codeBarre) { this.codeBarre = codeBarre; }

    public BigDecimal getCump() { return cump; }
    public void setCump(BigDecimal cump) { this.cump = cump; }

    public BigDecimal getPrixPlancher() { return prixPlancher; }
    public void setPrixPlancher(BigDecimal prixPlancher) { this.prixPlancher = prixPlancher; }

    public Taxe getTaxe() { return taxe; }
    public void setTaxe(Taxe taxe) { this.taxe = taxe; }

    public BigDecimal getPoidsKg() { return poidsKg; }
    public void setPoidsKg(BigDecimal poidsKg) { this.poidsKg = poidsKg; }

    public Integer getGarantieMois() { return garantieMois; }
    public void setGarantieMois(Integer garantieMois) { this.garantieMois = garantieMois; }

    public Boolean getSuiviSerie() { return suiviSerie; }
    public void setSuiviSerie(Boolean suiviSerie) { this.suiviSerie = suiviSerie; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    @Override
    public String getLibelleAffichage() {
        return referenceInterne + " — " + designation;
    }
}
