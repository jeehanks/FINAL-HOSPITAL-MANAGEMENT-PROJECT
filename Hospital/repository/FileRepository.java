package repository;

import exceptions.PersistenceException;
import model.Identifiable;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reusable file storage using Java serialization (uses GENERICS).
 *
 * Safety rules:
 *  1. Objects are COPIED when saved and when read, so changing an object by mistake
 *     never changes the stored data without calling save().
 *  2. A save writes a temporary file first, then moves it over the real file.
 *     If anything fails, the old file is untouched and memory is not changed.
 *  3. Methods are synchronized, so two threads cannot corrupt the data.
 */
public abstract class FileRepository<T extends Identifiable & Serializable> implements Repository<T> {

    private final Path file;
    private Map<String, T> data = new LinkedHashMap<>();

    protected FileRepository(Path file) throws PersistenceException {
        this.file = file;
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() throws PersistenceException {
        if (!Files.exists(file)) {
            return; // first run: no data yet
        }
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            data = (Map<String, T>) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenceException("Cannot read data file '" + file.getFileName()
                    + "'. The file may be damaged or unreadable.", e);
        }
    }

    @Override
    public synchronized void save(T entity) throws PersistenceException {
        Map<String, T> next = new LinkedHashMap<>(data);
        next.put(entity.getId(), copyOf(entity));
        writeToDisk(next);
        data = next; // memory changes only after the disk write succeeded
    }

    @Override
    public synchronized void delete(String id) throws PersistenceException {
        if (!data.containsKey(id)) {
            return;
        }
        Map<String, T> next = new LinkedHashMap<>(data);
        next.remove(id);
        writeToDisk(next);
        data = next;
    }

    @Override
    public synchronized Optional<T> findById(String id) {
        T found = data.get(id);
        return found == null ? Optional.empty() : Optional.of(copyOf(found));
    }

    @Override
    public synchronized List<T> findAll() {
        List<T> copies = new ArrayList<>();
        for (T item : data.values()) {
            copies.add(copyOf(item));
        }
        return copies;
    }

    @Override
    public synchronized boolean exists(String id) {
        return data.containsKey(id);
    }

    private void writeToDisk(Map<String, T> content) throws PersistenceException {
        Path temp = null;
        try {
            Path folder = file.toAbsolutePath().getParent();
            Files.createDirectories(folder);
            temp = Files.createTempFile(folder, "hospital", ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeObject(new LinkedHashMap<>(content));
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                    // nothing more we can do; the original data file is still safe
                }
            }
            throw new PersistenceException("Could not save data to '" + file.getFileName()
                    + "'. Your change was not saved.", e);
        }
    }

    @SuppressWarnings("unchecked")
    private T copyOf(T original) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(original);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
                return (T) in.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            // Only happens if a model class is not Serializable: a programming error.
            throw new IllegalStateException("Entity cannot be copied: " + original.getClass().getName(), e);
        }
    }
}
