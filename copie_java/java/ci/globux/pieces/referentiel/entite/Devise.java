package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteAuditee;
import ci.globux.pieces.commun.Identifiable;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.DynamicInsert;

/** Devises — table <code>devise</code>. */
@Entity
@Table(name = "devise")
@DynamicInsert
public class Devise extends EntiteAuditee implements Identifiable<String> {
    @Id
    @Column(name = "code", nullable = false, length = 3)
    private String code;

    @Column(name = "libelle", nullable = false, length = 40)
    private String libelle;

    @Column(name = "taux_vers_xof", nullable = false, precision = 15, scale = 6)
    private BigDecimal tauxVersXof;

    @Column(name = "date_taux", nullable = false)
    private LocalDate dateTaux = LocalDate.now();

    @Override
    public String getId() { return code; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Devise autre)) return false;
        return getId() != null && getId().equals(autre.getId());
    }

    @Override
    public int hashCode() { return Devise.class.hashCode(); }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public BigDecimal getTauxVersXof() { return tauxVersXof; }
    public void setTauxVersXof(BigDecimal tauxVersXof) { this.tauxVersXof = tauxVersXof; }

    public LocalDate getDateTaux() { return dateTaux; }
    public void setDateTaux(LocalDate dateTaux) { this.dateTaux = dateTaux; }

    @Override
    public String getLibelleAffichage() {
        return code + " — " + libelle;
    }
}
