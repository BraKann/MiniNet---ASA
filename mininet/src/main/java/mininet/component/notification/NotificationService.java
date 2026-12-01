package mininet.component.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import mininet.model.Event;
import mininet.model.Notification;
import mininet.ports.EventListener;
import mininet.ports.NotificationApi;
import mininet.ports.Repository;

/**
 * Composant NotificationService. Ports fournis : api (NotificationApi) et onEvent (EventListener).
 * Port requis : store (Repository).
 */
public class NotificationService implements NotificationApi, EventListener {

    private final Repository store;

    public NotificationService(Repository store) {
        this.store = store;
    }

    @Override
    public void onEvent(Event event) {
        String text = switch (event.type()) {
            case PostPublished -> event.actorId() + " a publié : " + event.payload();
            case MessageSent -> event.actorId() + " vous a envoyé un message";
        };
        for (String recipient : event.recipientIds()) {
            String id = UUID.randomUUID().toString();
            store.save("notifications", id, new Notification(id, recipient, text));
        }
    }

    @Override
    public List<Notification> getNotifications(String userId) {
        List<Notification> result = new ArrayList<>();
        for (Notification notification : store.<Notification>findAll("notifications")) {
            if (notification.userId().equals(userId)) {
                result.add(notification);
            }
        }
        Collections.reverse(result);
        return result;
    }
}
