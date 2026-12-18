package ci.globux.pieces.stock.entite;

import ci.globux.pieces.catalogue.entite.Article;
import ci.globux.pieces.commun.EntiteBase;
import ci.globux.pieces.referentiel.entite.Depot;
import ci.globux.pieces.vente.entite.LigneDocumentVente;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.annotations.DynamicInsert;

/** Numéros de série — table <code>numero_serie</code>. */
@Entity
@Table(name = "numero_serie")
@DynamicInsert
public class NumeroSerie extends EntiteBase {
    public static final List<String> VALEURS_STATUT = List.of("EN_STOCK", "VENDU", "RETOURNE", "REBUT");

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "numero", nullable = false, length = 60)
    private String numero;

    @Column(name = "statut", nullable = false, length = 10)
    private String statut = "EN_STOCK";

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @Column(name = "date_vente")
    private LocalDate dateVente;

    @Column(name = "fin_garantie")
    private LocalDate finGarantie;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "ligne_vente_id")
    private LigneDocumentVente ligneVente;

    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Depot getDepot() { return depot; }
    public void setDepot(Depot depot) { this.depot = depot; }

    public LocalDate getDateVente() { return dateVente; }
    public void setDateVente(LocalDate dateVente) { this.dateVente = dateVente; }

    public LocalDate getFinGarantie() { return finGarantie; }
    public void setFinGarantie(LocalDate finGarantie) { this.finGarantie = finGarantie; }

    public LigneDocumentVente getLigneVente() { return ligneVente; }
    public void setLigneVente(LigneDocumentVente ligneVente) { this.ligneVente = ligneVente; }

    @Override
    public String getLibelleAffichage() {
        return numero;
    }
}
