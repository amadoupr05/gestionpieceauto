package ci.globux.pieces.securite;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Sécurité : connexion par formulaire (pages JSF) et HTTP Basic (API REST). Les
 * droits sont donnés par dossier de pages, selon les rôles de la table role. Le
 * CSRF de Spring est désactivé : JSF protège déjà ses formulaires par le
 * ViewState côté serveur.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filtreSecurite(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                .requestMatchers(antMatcher("/acc.xhtml"), antMatcher("/login.xhtml"),
                        antMatcher("/jakarta.faces.resource/**"),
                        antMatcher("/error"), antMatcher("/verification.xhtml")).permitAll()
                .requestMatchers(antMatcher("/referentiel/**")).hasAnyRole("ADMIN", "GERANT")
                .requestMatchers(antMatcher("/audit/**")).hasRole("ADMIN")
                .requestMatchers(antMatcher("/etats/caisse.xhtml")).hasAnyRole("ADMIN", "GERANT", "COMPTABLE", "CAISSIER")
                .requestMatchers(antMatcher("/etats/**")).hasAnyRole("ADMIN", "GERANT", "COMPTABLE")
                .requestMatchers(antMatcher("/impression/commande_achat.xhtml")).hasAnyRole("ADMIN", "GERANT", "ACHETEUR", "COMPTABLE")
                .requestMatchers(antMatcher("/impression/**")).hasAnyRole("ADMIN", "GERANT", "VENDEUR", "CAISSIER", "COMPTABLE")
                .requestMatchers(antMatcher("/achat/reception.xhtml")).hasAnyRole("ADMIN", "GERANT", "ACHETEUR", "MAGASINIER")
                .requestMatchers(antMatcher("/achat/**")).hasAnyRole("ADMIN", "GERANT", "ACHETEUR", "COMPTABLE")
                .requestMatchers(antMatcher("/stock/**")).hasAnyRole("ADMIN", "GERANT", "MAGASINIER", "ACHETEUR")
                .requestMatchers(antMatcher("/caisse/**")).hasAnyRole("ADMIN", "GERANT", "CAISSIER", "COMPTABLE")
                .requestMatchers(antMatcher("/vente/**")).hasAnyRole("ADMIN", "GERANT", "VENDEUR", "CAISSIER", "COMPTABLE")
                .requestMatchers(antMatcher("/catalogue/prix_article.xhtml"), antMatcher("/catalogue/categorie_prix.xhtml"))
                .hasAnyRole("ADMIN", "GERANT")
                .requestMatchers(antMatcher("/catalogue/**")).hasAnyRole("ADMIN", "GERANT", "ACHETEUR", "MAGASINIER")
                .requestMatchers(antMatcher("/tiers/fournisseur.xhtml")).hasAnyRole("ADMIN", "GERANT", "ACHETEUR", "COMPTABLE")
                .requestMatchers(antMatcher("/tiers/**")).hasAnyRole("ADMIN", "GERANT", "VENDEUR", "CAISSIER", "COMPTABLE")
                .anyRequest().authenticated())
                .formLogin(f -> f
                .loginPage("/login.xhtml")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/index.xhtml", true)
                .failureUrl("/login.xhtml?erreur=1")
                .permitAll())
                .logout(l -> l
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.xhtml?deconnexion=1"))
                .httpBasic(Customizer.withDefaults())
                .headers(h -> h.frameOptions(fo -> fo.sameOrigin()));
        return http.build();
    }
}
