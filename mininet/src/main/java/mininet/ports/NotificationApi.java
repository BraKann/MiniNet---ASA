package mininet.ports;

import java.util.List;
import mininet.model.Notification;

/** Port fourni : NotificationService.api */
public interface NotificationApi {
    /** Notifications, de la plus récente à la plus ancienne. */
    List<Notification> getNotifications(String userId);
}
