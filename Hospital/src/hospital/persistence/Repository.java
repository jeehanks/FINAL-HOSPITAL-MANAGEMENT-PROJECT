package hospital.persistence;

import java.util.List;
import java.util.Optional;
import hospital.model.pharmacy.Medication;

/** Storage abstraction (DIP): services depend on this, never on files. */
public interface Repository<T extends Identifiable> {
    void save(T item);

    Optional<T> findById(String id);

    List<T> findAll();

    void delete(String id);
}
