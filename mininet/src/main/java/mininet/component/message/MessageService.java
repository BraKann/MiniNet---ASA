package mininet.component.message;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import mininet.model.Event;
import mininet.model.EventType;
import mininet.model.Message;
import mininet.ports.EventEmitter;
import mininet.ports.MessageApi;
import mininet.ports.QueueSender;
import mininet.ports.Repository;
import mininet.ports.UserApi;

/**
 * Composant MessageService. Port fourni : api (MessageApi).
 * Ports requis : userLookup (UserApi), store (Repository), emit (EventEmitter), send (QueueSender).
 */
public class MessageService implements MessageApi {

    private final UserApi userLookup;
    private final Repository store;
    private final EventEmitter emit;
    private final QueueSender send;

    public MessageService(UserApi userLookup, Repository store, EventEmitter emit, QueueSender send) {
        this.userLookup = userLookup;
        this.store = store;
        this.emit = emit;
        this.send = send;
    }

    @Override
    public Message send(String fromId, String toId, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Un message ne peut pas être vide");
        }
        userLookup.getUser(toId)
                .orElseThrow(() -> new IllegalArgumentException("Destinataire inconnu : " + toId));
        Message message = new Message(UUID.randomUUID().toString(), fromId, toId, content.trim());
        // Message asynchrone : déposé dans la file, livré plus tard dans Storage.inbox.
        send.send(message);
        // Événement : NotificationService prévient le destinataire.
        emit.emit(new Event(EventType.MessageSent, fromId, List.of(toId), message.content()));
        return message;
    }

    @Override
    public List<Message> getInbox(String userId) {
        List<Message> inbox = new ArrayList<>();
        for (Message message : store.<Message>findAll("messages")) {
            if (message.toId().equals(userId)) {
                inbox.add(message);
            }
        }
        return inbox;
    }
}
