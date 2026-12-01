package mininet.connector;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import mininet.model.Event;
import mininet.ports.EventEmitter;
import mininet.ports.EventListener;

/**
 * Connecteur de type EventT. Rôles : emitter (EventEmitter) et listener (EventListener).
 * L'émetteur signale un fait sans attendre de réponse et sans connaître l'écouteur.
 */
public class EventConnector implements EventEmitter {

    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    /** Attachement du rôle listener. */
    public void addListener(EventListener listener) {
        listeners.add(listener);
    }

    /** Rôle emitter. Une erreur chez un écouteur n'affecte jamais l'émetteur. */
    @Override
    public void emit(Event event) {
        for (EventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException e) {
                System.err.println("[EventConnector] erreur chez un écouteur : " + e.getMessage());
            }
        }
    }
}
