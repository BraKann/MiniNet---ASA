package mininet.ports;

import mininet.model.Event;

/** Port fourni : NotificationService.onEvent (rôle listener du connecteur EventT). */
public interface EventListener {
    void onEvent(Event event);
}
