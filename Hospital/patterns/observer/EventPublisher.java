package patterns.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * OBSERVER pattern (subject side), written once and reused by both services.
 * A listener that crashes must never break the real operation, so errors are only logged.
 */
public class EventPublisher<L> {
    private static final Logger LOG = Logger.getLogger(EventPublisher.class.getName());

    private final List<L> listeners = new CopyOnWriteArrayList<>();

    public void add(L listener) {
        listeners.add(listener);
    }

    public void remove(L listener) {
        listeners.remove(listener);
    }

    public void publish(Consumer<L> event) {
        for (L listener : listeners) {
            try {
                event.accept(listener);
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "A listener failed and was skipped", e);
            }
        }
    }
}
