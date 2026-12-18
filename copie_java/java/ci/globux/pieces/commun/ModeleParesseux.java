package ci.globux.pieces.commun;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Modèle de tableau PrimeFaces paginé côté serveur : seules les lignes de la page affichée sont chargées. */
public class ModeleParesseux<T extends Identifiable<ID>, ID> extends LazyDataModel<T> {

    /** Fournit le texte de recherche courant. */
    public interface Recherche extends Supplier<String>, Serializable {
    }

    private final transient CrudService<T, ID> service;
    private final Recherche recherche;

    public ModeleParesseux(CrudService<T, ID> service, Recherche recherche) {
        this.service = service;
        this.recherche = recherche;
    }

    @Override
    public int count(Map<String, FilterMeta> filtres) {
        return (int) service.compter(recherche.get());
    }

    @Override
    public List<T> load(int premier, int taille, Map<String, SortMeta> tris, Map<String, FilterMeta> filtres) {
        Sort tri = Sort.unsorted();
        if (tris != null) {
            for (SortMeta meta : tris.values()) {
                if (meta.getOrder() == SortOrder.ASCENDING) {
                    tri = tri.and(Sort.by(Sort.Direction.ASC, meta.getField()));
                } else if (meta.getOrder() == SortOrder.DESCENDING) {
                    tri = tri.and(Sort.by(Sort.Direction.DESC, meta.getField()));
                }
            }
        }
        if (tri.isUnsorted()) {
            tri = Sort.by(Sort.Direction.DESC, service.getChampId());
        }
        int page = taille > 0 ? premier / taille : 0;
        return service.rechercher(recherche.get(), PageRequest.of(page, Math.max(taille, 1), tri)).getContent();
    }

    @Override
    public String getRowKey(T objet) {
        return String.valueOf(objet.getId());
    }

    @Override
    @SuppressWarnings("unchecked")
    public T getRowData(String cle) {
        Object donnees = getWrappedData();
        if (donnees instanceof List<?> liste) {
            for (Object o : liste) {
                T t = (T) o;
                if (cle.equals(String.valueOf(t.getId()))) {
                    return t;
                }
            }
        }
        return null;
    }
}
