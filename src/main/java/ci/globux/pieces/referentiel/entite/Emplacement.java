package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

/** Emplacements — table <code>emplacement</code>. */
@Entity
@Table(name = "emplacement")
@DynamicInsert
public class Emplacement extends EntiteBase {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @Column(name = "allee", length = 10)
    private String allee;

    @Column(name = "rayon", length = 10)
    private String rayon;

    @Column(name = "etagere", length = 10)
    private String etagere;

    @Column(name = "code_barre", unique = true, length = 50)
    private String codeBarre;

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getAllee() { return allee; }
    public void setAllee(String allee) { this.allee = allee; }

    public String getRayon() { return rayon; }
    public void setRayon(String rayon) { this.rayon = rayon; }

    public String getEtagere() { return etagere; }
    public void setEtagere(String etagere) { this.etagere = etagere; }

    public String getCodeBarre() { return codeBarre; }
    public void setCodeBarre(String codeBarre) { this.codeBarre = codeBarre; }

    @Override
    public String getLibelleAffichage() {
        return code;
    }
}
