package mininet.ports;

import mininet.model.Event;

/** Rôle emitter du connecteur EventT : ce que PostManager et MessageService requièrent (port emit). */
public interface EventEmitter {
    void emit(Event event);
}
