package ci.globux.pieces.commun;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** API REST en lecture : GET /api/xxx?q=texte&page=0&size=20 et GET /api/xxx/{id}. */
public abstract class LectureApi<T extends Identifiable<ID>, ID> {

    protected final CrudService<T, ID> service;

    protected LectureApi(CrudService<T, ID> service) {
        this.service = service;
    }

    @GetMapping
    public Page<T> lister(@RequestParam(name = "q", defaultValue = "") String q, Pageable pageable) {
        return service.rechercher(q, pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<T> lire(@PathVariable("id") ID id) {
        return ResponseEntity.of(service.trouver(id));
    }
}
