package repository;

import exceptions.PersistenceException;
import model.Identifiable;

import java.util.List;
import java.util.Optional;

/**
 * Generic storage contract. Services depend on this abstraction, never on files.
 * (Dependency Inversion: we could replace the file storage with a database later.)
 */
public interface Repository<T extends Identifiable> {

    void save(T entity) throws PersistenceException;

    Optional<T> findById(String id);

    List<T> findAll();

    void delete(String id) throws PersistenceException;

    boolean exists(String id);
}
