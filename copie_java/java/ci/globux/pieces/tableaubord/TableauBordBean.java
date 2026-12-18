package ci.globux.pieces.tableaubord;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Indicateurs du tableau de bord (index.xhtml), lus dans les vues SQL du schéma pieces_auto. */
@Component("tableauBordBean")
@ViewScoped
public class TableauBordBean implements Serializable {

    private final transient JdbcTemplate jdbc;

    private long nombreArticles;
    private BigDecimal valeurStock;
    private long nombreAlertes;
    private BigDecimal totalCreances;
    private BigDecimal ventesDuJour;
    private List<Map<String, Object>> alertes;
    private List<Map<String, Object>> creances;

    public TableauBordBean(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void charger() {
        nombreArticles = valeur("SELECT count(*) FROM pieces_auto.article WHERE actif", Long.class, 0L);
        valeurStock = valeur("SELECT coalesce(sum(valeur_stock), 0) FROM pieces_auto.v_stock_disponible", BigDecimal.class, BigDecimal.ZERO);
        nombreAlertes = valeur("SELECT count(*) FROM pieces_auto.v_alerte_stock", Long.class, 0L);
        totalCreances = valeur("SELECT coalesce(sum(reste_du), 0) FROM pieces_auto.v_creances_clients", BigDecimal.class, BigDecimal.ZERO);
        ventesDuJour = valeur("SELECT coalesce(sum(total_ttc), 0) FROM pieces_auto.document_vente "
                + "WHERE type IN ('FACTURE','TICKET') AND statut <> 'ANNULE' AND date_document::date = current_date",
                BigDecimal.class, BigDecimal.ZERO);
        alertes = jdbc.queryForList("SELECT * FROM pieces_auto.v_alerte_stock ORDER BY quantite LIMIT 10");
        creances = jdbc.queryForList("SELECT * FROM pieces_auto.v_creances_clients ORDER BY jours_retard DESC LIMIT 10");
    }

    private <V> V valeur(String sql, Class<V> type, V defaut) {
        V v = jdbc.queryForObject(sql, type);
        return v == null ? defaut : v;
    }

    public long getNombreArticles() { return nombreArticles; }
    public BigDecimal getValeurStock() { return valeurStock; }
    public long getNombreAlertes() { return nombreAlertes; }
    public BigDecimal getTotalCreances() { return totalCreances; }
    public BigDecimal getVentesDuJour() { return ventesDuJour; }
    public List<Map<String, Object>> getAlertes() { return alertes; }
    public List<Map<String, Object>> getCreances() { return creances; }
}
