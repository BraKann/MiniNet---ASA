package mininet.ports;

import java.util.List;
import mininet.model.Post;

/** Port fourni : PostManager.api */
public interface PostApi {
    Post publish(String userId, String content);

    /** Publications des amis, de la plus récente à la plus ancienne. */
    List<Post> getFeed(String userId);
}
