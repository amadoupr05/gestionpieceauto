package ci.globux.pieces.caisse.web;

import java.io.Serializable;
import java.math.BigDecimal;

/** Une ligne du comptage de caisse : billet ou pièce en francs CFA, et le nombre compté. */
public class Coupure implements Serializable {

    private final int valeur;
    private final String nature;
    private Integer quantite;

    public Coupure(int valeur, String nature) {
        this.valeur = valeur;
        this.nature = nature;
    }

    public BigDecimal getTotal() {
        return BigDecimal.valueOf((long) valeur * (quantite == null ? 0 : quantite));
    }

    public int getValeur() { return valeur; }
    public String getNature() { return nature; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
}
