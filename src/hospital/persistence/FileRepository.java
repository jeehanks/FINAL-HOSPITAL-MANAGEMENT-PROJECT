package hospital.persistence;

import hospital.Exception.PersistenceException;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Generic file-backed repository (Java serialization).
 * Reliability: (1) writes go to a temp file then atomically replace the real
 * file,
 * (2) if saving fails the in-memory change is rolled back, (3) callers only
 * ever get
 * defensive copies, so mutating an object never changes stored data without
 * save().
 */
public class FileRepository<T extends Identifiable & Serializable> implements Repository<T> {
    private final Path file;
    private Map<String, T> data = new LinkedHashMap<>();

    public FileRepository(String filePath) {
        this.file = Paths.get(filePath).toAbsolutePath();
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!Files.exists(file))
            return; // first run: start empty
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            data = (LinkedHashMap<String, T>) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenceException("Cannot read data file '" + file + "'. It may be corrupt or inaccessible.",
                    e);
        }
    }

    @Override
    public synchronized void save(T item) {
        T old = data.get(item.getId());
        data.put(item.getId(), copy(item));
        try {
            flush();
        } catch (PersistenceException e) { // roll back: never leave memory ahead of disk
            if (old == null)
                data.remove(item.getId());
            else
                data.put(item.getId(), old);
            throw e;
        }
    }

    @Override
    public synchronized Optional<T> findById(String id) {
        T t = data.get(id);
        return t == null ? Optional.empty() : Optional.of(copy(t));
    }

    @Override
    public synchronized List<T> findAll() {
        List<T> out = new ArrayList<>();
        for (T t : data.values())
            out.add(copy(t));
        return out;
    }

    @Override
    public synchronized void delete(String id) {
        T old = data.remove(id);
        if (old == null)
            return;
        try {
            flush();
        } catch (PersistenceException e) {
            data.put(id, old);
            throw e;
        }
    }

    private void flush() {
        Path tmp = null;
        try {
            Files.createDirectories(file.getParent());
            tmp = Files.createTempFile(file.getParent(), "repo", ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(tmp)))) {
                out.writeObject(data);
            }
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            if (tmp != null)
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {
                }
            throw new PersistenceException("Could not save data to '" + file + "'. Your change was not applied.", e);
        }
    }

    @SuppressWarnings("unchecked")
    private T copy(T item) {
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            try (ObjectOutputStream o = new ObjectOutputStream(bo)) {
                o.writeObject(item);
            }
            try (ObjectInputStream i = new ObjectInputStream(new ByteArrayInputStream(bo.toByteArray()))) {
                return (T) i.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenceException("Internal copy failed", e);
        }
    }
}
