package ci.globux.pieces.commun;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

@Transactional(readOnly = true)
public abstract class CrudService<T extends Identifiable<ID>, ID> {

    public record Filtre(String champ, Object valeur, boolean exact) {
    }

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
        return rechercher(texte, null, pageable);
    }

    public Page<T> rechercher(String texte, List<Filtre> filtres, Pageable pageable) {
        return specifications.findAll(specification(texte, filtres), pageable);
    }

    public long compter(String texte) {
        return compter(texte, null);
    }

    public long compter(String texte, List<Filtre> filtres) {
        return specifications.count(specification(texte, filtres));
    }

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

    protected void valider(T entite) {
    }

    private void journaliser(String action, T entite) {
        if (journal != null) {
            journal.journaliser(action, entite.getClass().getSimpleName(), entite.getId());
        }
    }

    private Specification<T> specification(String texte, List<Filtre> filtres) {
        return Specification.<T>where(specificationRecherche(texte)).and(specificationFiltres(filtres));
    }

    protected Specification<T> specificationRecherche(String texte) {
        return (racine, requete, cb) -> {
            if (texte == null || texte.isBlank() || champsRecherche.isEmpty()) {
                return null;
            }
            String motif = "%" + texte.trim().toLowerCase() + "%";
            Map<String, From<?, ?>> jointures = new HashMap<>();
            List<Predicate> conditions = new ArrayList<>();
            for (String champ : champsRecherche) {
                conditions.add(cb.like(cb.lower(chemin(racine, champ, jointures)), motif));
            }
            return cb.or(conditions.toArray(new Predicate[0]));
        };
    }

    protected Specification<T> specificationFiltres(List<Filtre> filtres) {
        if (filtres == null || filtres.isEmpty()) {
            return null;
        }
        return (racine, requete, cb) -> {
            Map<String, From<?, ?>> jointures = new HashMap<>();
            List<Predicate> conditions = new ArrayList<>();
            for (Filtre filtre : filtres) {
                if (filtre.valeur() == null || filtre.valeur().toString().isBlank()) {
                    continue;
                }
                try {
                    Path<?> chemin = cheminGenerique(racine, filtre.champ(), jointures);
                    conditions.add(condition(cb, chemin, filtre));
                } catch (IllegalArgumentException e) {
                    continue;
                }
            }
            return conditions.isEmpty() ? null : cb.and(conditions.toArray(new Predicate[0]));
        };
    }

    private static Predicate condition(CriteriaBuilder cb, Path<?> chemin, Filtre filtre) {
        String texte = filtre.valeur().toString().trim();
        if (filtre.exact()) {
            Class<?> type = chemin.getJavaType();
            if (type.isEnum()) {
                return cb.equal(chemin, convertirEnum(type, filtre.valeur()));
            }
            if (type == Boolean.class || type == boolean.class) {
                return cb.equal(chemin, Boolean.valueOf(texte));
            }
            return cb.equal(cb.lower(chemin.as(String.class)), texte.toLowerCase());
        }
        return cb.like(cb.lower(chemin.as(String.class)), "%" + texte.toLowerCase() + "%");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object convertirEnum(Class<?> type, Object valeur) {
        if (type.isInstance(valeur)) {
            return valeur;
        }
        return Enum.valueOf((Class) type, valeur.toString().trim());
    }

    private static Expression<String> chemin(From<?, ?> racine, String champ, Map<String, From<?, ?>> jointures) {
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

    private static Path<?> cheminGenerique(From<?, ?> racine, String champ, Map<String, From<?, ?>> jointures) {
        String[] parties = champ.split("\\.");
        From<?, ?> courant = racine;
        StringBuilder cle = new StringBuilder();
        for (int i = 0; i < parties.length - 1; i++) {
            cle.append(parties[i]).append('.');
            final From<?, ?> parent = courant;
            final String relation = parties[i];
            courant = jointures.computeIfAbsent(cle.toString(), k -> parent.join(relation, JoinType.LEFT));
        }
        return courant.get(parties[parties.length - 1]);
    }
}