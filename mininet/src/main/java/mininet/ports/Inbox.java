package mininet.ports;

import mininet.model.Message;

/** Port fourni : Storage.inbox (rôle receiver du connecteur AsyncT). */
public interface Inbox {
    void deliver(Message message);
}
