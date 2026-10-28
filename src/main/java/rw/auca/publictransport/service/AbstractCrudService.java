
package rw.auca.publictransport.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Shared CRUD operations.
 * Entity-specific rules belong in concrete services.
 */
public abstract class AbstractCrudService<T> {

    protected final JpaRepository<T, UUID> repository;

    protected AbstractCrudService(
            JpaRepository<T, UUID> repository) {
        this.repository = repository;
    }

    public List<T> findAll() {
        return repository.findAll();
    }

    public Optional<T> findById(UUID id) {
        return repository.findById(id);
    }

    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    public T save(T entity) {
        return repository.save(entity);
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
