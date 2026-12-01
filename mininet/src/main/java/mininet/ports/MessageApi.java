package mininet.ports;

import java.util.List;
import mininet.model.Message;

/** Port fourni : MessageService.api */
public interface MessageApi {
    Message send(String fromId, String toId, String content);

    /** Messages reçus, du plus ancien au plus récent. */
    List<Message> getInbox(String userId);
}
