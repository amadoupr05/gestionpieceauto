package ci.globux.pieces.caisse.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Récapitulatif d'une session de caisse (affichage en direct, état X, ticket Z). */
public class ResumeCaisse implements Serializable {

    private BigDecimal fondInitial = BigDecimal.ZERO;
    private List<Map<String, Object>> encaissements = List.of();   // code, mode, nombre, montant
    private List<Map<String, Object>> mouvements = List.of();      // date_mouvement, type, motif, montant
    private BigDecimal especes = BigDecimal.ZERO;
    private BigDecimal autresModes = BigDecimal.ZERO;
    private BigDecimal apports = BigDecimal.ZERO;
    private BigDecimal depenses = BigDecimal.ZERO;
    private BigDecimal retraits = BigDecimal.ZERO;
    private BigDecimal versements = BigDecimal.ZERO;
    private long nombreReglements;

    /** Espèces attendues dans le tiroir : fond + espèces encaissées + apports − dépenses − retraits − versements. */
    public BigDecimal getEspecesTheoriques() {
        return fondInitial.add(especes).add(apports).subtract(depenses).subtract(retraits).subtract(versements);
    }

    public BigDecimal getTotalEncaisse() {
        return especes.add(autresModes);
    }

    public BigDecimal getFondInitial() { return fondInitial; }
    public void setFondInitial(BigDecimal fondInitial) { this.fondInitial = fondInitial; }
    public List<Map<String, Object>> getEncaissements() { return encaissements; }
    public void setEncaissements(List<Map<String, Object>> encaissements) { this.encaissements = encaissements; }
    public List<Map<String, Object>> getMouvements() { return mouvements; }
    public void setMouvements(List<Map<String, Object>> mouvements) { this.mouvements = mouvements; }
    public BigDecimal getEspeces() { return especes; }
    public void setEspeces(BigDecimal especes) { this.especes = especes; }
    public BigDecimal getAutresModes() { return autresModes; }
    public void setAutresModes(BigDecimal autresModes) { this.autresModes = autresModes; }
    public BigDecimal getApports() { return apports; }
    public void setApports(BigDecimal apports) { this.apports = apports; }
    public BigDecimal getDepenses() { return depenses; }
    public void setDepenses(BigDecimal depenses) { this.depenses = depenses; }
    public BigDecimal getRetraits() { return retraits; }
    public void setRetraits(BigDecimal retraits) { this.retraits = retraits; }
    public BigDecimal getVersements() { return versements; }
    public void setVersements(BigDecimal versements) { this.versements = versements; }
    public long getNombreReglements() { return nombreReglements; }
    public void setNombreReglements(long nombreReglements) { this.nombreReglements = nombreReglements; }
}
