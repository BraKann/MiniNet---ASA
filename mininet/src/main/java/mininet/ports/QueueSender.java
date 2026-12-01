package mininet.ports;

import mininet.model.Message;

/** Rôle sender du connecteur AsyncT : ce que MessageService requiert (port send). */
public interface QueueSender {
    void send(Message message);
}
