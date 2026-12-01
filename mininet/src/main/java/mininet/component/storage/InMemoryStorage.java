package mininet.component.storage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mininet.model.Message;
import mininet.ports.Inbox;
import mininet.ports.Repository;

/**
 * Composant Storage. Ports fournis : repo (Repository) et inbox (Inbox).
 * Persistance en mémoire ; ne requiert aucun autre composant (feuille de l'architecture).
 */
public class InMemoryStorage implements Repository, Inbox {

    private final Map<String, Map<String, Object>> data = new HashMap<>();

    // ---- port repo ----

    @Override
    public synchronized <T> void save(String collection, String key, T value) {
        data.computeIfAbsent(collection, c -> new LinkedHashMap<>()).put(key, value);
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized <T> Optional<T> find(String collection, String key) {
        Map<String, Object> items = data.get(collection);
        return items == null ? Optional.empty() : Optional.ofNullable((T) items.get(key));
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized <T> List<T> findAll(String collection) {
        Map<String, Object> items = data.get(collection);
        return items == null ? List.of() : new ArrayList<>((Collection<T>) (Collection<?>) items.values());
    }

    @Override
    public synchronized void delete(String collection, String key) {
        Map<String, Object> items = data.get(collection);
        if (items != null) {
            items.remove(key);
        }
    }

    // ---- port inbox ----

    @Override
    public void deliver(Message message) {
        save("messages", message.id(), message);
    }
}
