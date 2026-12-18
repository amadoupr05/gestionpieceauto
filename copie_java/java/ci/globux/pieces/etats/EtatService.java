package ci.globux.pieces.etats;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Requêtes des états (rapports). Les avoirs sont comptés en négatif dans les ventes.
 * Les documents en brouillon ou annulés sont exclus.
 */
@Service
@Transactional(readOnly = true)
public class EtatService {

    private static final String FILTRE_VENTES =
            " d.type IN ('FACTURE','TICKET','AVOIR') AND d.statut NOT IN ('BROUILLON','ANNULE')"
            + " AND d.date_document::date BETWEEN ? AND ? AND (?::bigint IS NULL OR d.magasin_id = ?) ";
    private static final String SIGNE = "(CASE WHEN d.type = 'AVOIR' THEN -1 ELSE 1 END)";

    private final JdbcTemplate jdbc;

    public EtatService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Journal des ventes : un document par ligne. */
    public List<Map<String, Object>> ventes(LocalDate du, LocalDate au, Long magasinId) {
        return jdbc.queryForList("SELECT d.date_document AS date_document, d.type, d.numero,"
                + " coalesce(c.nom, 'Client comptoir') AS client, m.nom AS magasin, u.nom AS vendeur,"
                + " " + SIGNE + " * d.total_ht AS total_ht, " + SIGNE + " * d.total_tva AS total_tva,"
                + " " + SIGNE + " * d.total_ttc AS total_ttc, " + SIGNE + " * d.montant_regle AS montant_regle,"
                + " " + SIGNE + " * (d.total_ttc - d.montant_regle) AS reste_du, d.statut"
                + " FROM pieces_auto.document_vente d"
                + " JOIN pieces_auto.magasin m ON m.id = d.magasin_id"
                + " JOIN pieces_auto.utilisateur u ON u.id = d.vendeur_id"
                + " LEFT JOIN pieces_auto.client c ON c.id = d.client_id"
                + " WHERE" + FILTRE_VENTES + " ORDER BY d.date_document, d.numero",
                du, au, magasinId, magasinId);
    }

    /** Ventes par article : quantités, chiffre d'affaires HT, coût (CUMP au moment de la vente) et marge. */
    public List<Map<String, Object>> ventesParArticle(LocalDate du, LocalDate au, Long magasinId) {
        return jdbc.queryForList("SELECT a.reference_interne, a.designation, f.libelle AS famille,"
                + " sum(" + SIGNE + " * l.quantite) AS quantite,"
                + " sum(" + SIGNE + " * l.montant_ht) AS chiffre_affaires,"
                + " sum(" + SIGNE + " * l.quantite * l.cout_unitaire) AS cout,"
                + " sum(" + SIGNE + " * (l.montant_ht - l.quantite * l.cout_unitaire)) AS marge"
                + " FROM pieces_auto.ligne_document_vente l"
                + " JOIN pieces_auto.document_vente d ON d.id = l.document_vente_id"
                + " JOIN pieces_auto.article a ON a.id = l.article_id"
                + " JOIN pieces_auto.famille f ON f.id = a.famille_id"
                + " WHERE" + FILTRE_VENTES
                + " GROUP BY a.id, a.reference_interne, a.designation, f.libelle ORDER BY chiffre_affaires DESC",
                du, au, magasinId, magasinId);
    }

    /** Stock valorisé au CUMP, par article et par dépôt. */
    public List<Map<String, Object>> stock(Long depotId, boolean seulementAlertes) {
        return jdbc.queryForList("SELECT v.reference_interne, v.designation, f.libelle AS famille, v.depot,"
                + " v.quantite, v.reservee, v.disponible, a.cump, v.valeur_stock,"
                + " (SELECT max(s.stock_min) FROM pieces_auto.stock s WHERE s.article_id = v.article_id AND s.depot_id = v.depot_id) AS stock_min"
                + " FROM pieces_auto.v_stock_disponible v"
                + " JOIN pieces_auto.article a ON a.id = v.article_id"
                + " JOIN pieces_auto.famille f ON f.id = a.famille_id"
                + " WHERE (?::bigint IS NULL OR v.depot_id = ?)"
                + (seulementAlertes ? " AND EXISTS (SELECT 1 FROM pieces_auto.stock s WHERE s.article_id = v.article_id"
                        + " AND s.depot_id = v.depot_id AND s.stock_min IS NOT NULL AND v.quantite <= s.stock_min)" : "")
                + " ORDER BY v.designation, v.depot",
                depotId, depotId);
    }

    /** Balance âgée des créances clients (factures validées non soldées). */
    public List<Map<String, Object>> creances() {
        return jdbc.queryForList("SELECT code, nom, count(*) AS nb_factures, sum(reste_du) AS total,"
                + " sum(CASE WHEN coalesce(jours_retard, 0) = 0 THEN reste_du ELSE 0 END) AS non_echu,"
                + " sum(CASE WHEN jours_retard BETWEEN 1 AND 30 THEN reste_du ELSE 0 END) AS j1_30,"
                + " sum(CASE WHEN jours_retard BETWEEN 31 AND 60 THEN reste_du ELSE 0 END) AS j31_60,"
                + " sum(CASE WHEN jours_retard BETWEEN 61 AND 90 THEN reste_du ELSE 0 END) AS j61_90,"
                + " sum(CASE WHEN jours_retard > 90 THEN reste_du ELSE 0 END) AS plus_90"
                + " FROM pieces_auto.v_creances_clients GROUP BY code, nom ORDER BY total DESC");
    }

    /** Encaissements par jour et par mode de paiement. */
    public List<Map<String, Object>> encaissements(LocalDate du, LocalDate au) {
        return jdbc.queryForList("SELECT r.date_reglement::date AS jour, mp.libelle AS mode,"
                + " count(*) AS nombre, sum(r.montant) AS montant"
                + " FROM pieces_auto.reglement r JOIN pieces_auto.mode_paiement mp ON mp.id = r.mode_paiement_id"
                + " WHERE r.statut = 'VALIDE' AND r.date_reglement::date BETWEEN ? AND ?"
                + " GROUP BY r.date_reglement::date, mp.libelle ORDER BY jour, mode", du, au);
    }

    /** Mouvements de caisse hors ventes (dépenses, apports, retraits, versements). */
    public List<Map<String, Object>> mouvementsCaisse(LocalDate du, LocalDate au) {
        return jdbc.queryForList("SELECT mc.date_mouvement, mc.type, mc.motif, u.nom AS utilisateur,"
                + " CASE WHEN mc.type = 'APPORT' THEN mc.montant ELSE -mc.montant END AS montant"
                + " FROM pieces_auto.mouvement_caisse mc JOIN pieces_auto.utilisateur u ON u.id = mc.utilisateur_id"
                + " WHERE mc.date_mouvement::date BETWEEN ? AND ? ORDER BY mc.date_mouvement", du, au);
    }

    /** Achats par fournisseur, convertis en FCFA au taux de chaque commande. */
    public List<Map<String, Object>> achatsParFournisseur(LocalDate du, LocalDate au) {
        return jdbc.queryForList("SELECT f.code, f.nom, f.pays, count(*) AS nb_commandes,"
                + " sum(round(c.total_devise * c.taux_change, 0)) AS montant_xof,"
                + " sum(CASE WHEN c.statut = 'RECUE' THEN round(c.total_devise * c.taux_change, 0) ELSE 0 END) AS recu_xof,"
                + " sum(CASE WHEN c.statut IN ('ENVOYEE','PARTIELLE') THEN round(c.total_devise * c.taux_change, 0) ELSE 0 END) AS en_cours_xof"
                + " FROM pieces_auto.commande_achat c JOIN pieces_auto.fournisseur f ON f.id = c.fournisseur_id"
                + " WHERE c.statut <> 'ANNULEE' AND c.date_commande BETWEEN ? AND ?"
                + " GROUP BY f.code, f.nom, f.pays ORDER BY montant_xof DESC", du, au);
    }
}
