package ci.globux.pieces.commun;

import java.time.Year;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Numérotation chronologique et continue des documents : PREFIXE-AAAA-00001 (règle RG03).
 * Un verrou transactionnel PostgreSQL empêche deux utilisateurs d'obtenir le même numéro.
 */
@Service
public class Numerotation {

    private final JdbcTemplate jdbc;

    public Numerotation(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param table   table du document (constante interne, jamais une saisie utilisateur)
     * @param prefixe préfixe du numéro, ex. « FAC »
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public String prochain(String table, String prefixe) {
        String base = prefixe + "-" + Year.now().getValue() + "-";
        jdbc.queryForList("SELECT pg_advisory_xact_lock(hashtext(?))", table + ":" + base);
        Integer dernier = jdbc.queryForObject(
                "SELECT coalesce(max(substring(numero from '[0-9]+$')::int), 0) FROM pieces_auto." + table
                        + " WHERE numero LIKE ?", Integer.class, base + "%");
        return base + String.format("%05d", (dernier == null ? 0 : dernier) + 1);
    }
}
