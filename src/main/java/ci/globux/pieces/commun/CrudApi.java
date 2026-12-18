package ci.globux.pieces.commun;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** API REST complète : lecture + POST, PUT /{id}, DELETE /{id}. */
public abstract class CrudApi<T extends Identifiable<ID>, ID> extends LectureApi<T, ID> {

    protected CrudApi(CrudService<T, ID> service) {
        super(service);
    }

    @PostMapping
    public T creer(@RequestBody T entite) {
        return service.enregistrer(entite);
    }

    @PutMapping("/{id}")
    public ResponseEntity<T> modifier(@PathVariable("id") ID id, @RequestBody T entite) {
        if (!id.equals(entite.getId())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.enregistrer(entite));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") ID id) {
        service.trouver(id).ifPresent(service::supprimer);
        return ResponseEntity.noContent().build();
    }
}
