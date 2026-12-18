package ci.globux.pieces.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Active l'audit JPA : created_at / created_by / updated_at / updated_by sont remplis automatiquement. */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditeurConnecte")
public class JpaConfig {
}
