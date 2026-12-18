package ci.globux.pieces.referentiel.entite;

import ci.globux.pieces.commun.EntiteBase;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.DynamicInsert;

/** Rôles — table <code>role</code>. */
@Entity
@Table(name = "role")
@DynamicInsert
public class Role extends EntiteBase {
    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "libelle", nullable = false, length = 80)
    private String libelle;

    @ColumnTransformer(write = "?::jsonb")
    @Column(name = "permissions", nullable = false, columnDefinition = "jsonb")
    private String permissions = "[]";

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getPermissions() { return permissions; }
    public void setPermissions(String permissions) { this.permissions = permissions; }

    @Override
    public String getLibelleAffichage() {
        return libelle;
    }
}
