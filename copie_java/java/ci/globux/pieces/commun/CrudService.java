package ci.globux.pieces.commun;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service générique : recherche paginée, lecture, enregistrement et suppression.
 * Chaque service métier hérite de cette classe et redéfinit {@link #valider(Identifiable)} pour ses règles.
 */
@Transactional(readOnly = true)
public abstract class CrudService<T extends Identifiable<ID>, ID> {

    protected final JpaRepository<T, ID> repository;
    protected final JpaSpecificationExecutor<T> specifications;
    private final String champId;
    private final List<String> champsRecherche;
    private JournalService journal;

    protected CrudService(JpaRepository<T, ID> repository, JpaSpecificationExecutor<T> specifications,
                          String champId, List<String> champsRecherche) {
        this.repository = repository;
        this.specifications = specifications;
        this.champId = champId;
        this.champsRecherche = champsRecherche;
    }

    @Autowired
    public void setJournal(JournalService journal) {
        this.journal = journal;
    }

    public String getChampId() {
        return champId;
    }

    public Page<T> rechercher(String texte, Pageable pageable) {
        return specifications.findAll(specificationRecherche(texte), pageable);
    }

    public long compter(String texte) {
        return specifications.count(specificationRecherche(texte));
    }

    /** Suggestions pour les champs d'auto-complétion (20 résultats maximum). */
    public List<T> suggestions(String texte) {
        return rechercher(texte, PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, champId))).getContent();
    }

    public Optional<T> trouver(ID id) {
        return id == null ? Optional.empty() : repository.findById(id);
    }

    public List<T> tous() {
        return repository.findAll();
    }

    @Transactional
    public T enregistrer(T entite) {
        valider(entite);
        boolean nouveau = entite.getId() == null
                || (entite instanceof EntiteAuditee auditee && auditee.getVersion() == null);
        T resultat = repository.saveAndFlush(entite);
        journaliser(nouveau ? "CREATION" : "MODIFICATION", resultat);
        return resultat;
    }

    @Transactional
    public void supprimer(T entite) {
        repository.delete(entite);
        repository.flush();
        journaliser("SUPPRESSION", entite);
    }

    /** Règles de gestion propres à l'entité : lever une {@link RegleMetierException} en cas d'erreur. */
    protected void valider(T entite) {
    }

    private void journaliser(String action, T entite) {
        if (journal != null) {
            journal.journaliser(action, entite.getClass().getSimpleName(), entite.getId());
        }
    }

    /**
     * Recherche « contient » (insensible à la casse) sur toutes les colonnes texte déclarées.
     * Un champ peut traverser une relation : « article.designation » (jointure externe gauche).
     */
    protected Specification<T> specificationRecherche(String texte) {
        return (racine, requete, cb) -> {
            if (texte == null || texte.isBlank() || champsRecherche.isEmpty()) {
                return null;
            }
            String motif = "%" + texte.trim().toLowerCase() + "%";
            java.util.Map<String, From<?, ?>> jointures = new java.util.HashMap<>();
            List<Predicate> conditions = new ArrayList<>();
            for (String champ : champsRecherche) {
                conditions.add(cb.like(cb.lower(chemin(racine, champ, jointures)), motif));
            }
            return cb.or(conditions.toArray(new Predicate[0]));
        };
    }

    /** Résout « a.b.c » en créant (une seule fois par relation) les jointures externes nécessaires. */
    private static Expression<String> chemin(From<?, ?> racine, String champ, java.util.Map<String, From<?, ?>> jointures) {
        String[] parties = champ.split("\\.");
        From<?, ?> courant = racine;
        StringBuilder cle = new StringBuilder();
        for (int i = 0; i < parties.length - 1; i++) {
            cle.append(parties[i]).append('.');
            final From<?, ?> parent = courant;
            final String relation = parties[i];
            courant = jointures.computeIfAbsent(cle.toString(), k -> parent.join(relation, JoinType.LEFT));
        }
        Path<String> feuille = courant.get(parties[parties.length - 1]);
        return feuille;
    }
}
