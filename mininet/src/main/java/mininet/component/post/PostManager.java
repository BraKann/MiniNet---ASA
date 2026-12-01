package mininet.component.post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import mininet.model.Event;
import mininet.model.EventType;
import mininet.model.Post;
import mininet.ports.EventEmitter;
import mininet.ports.FriendApi;
import mininet.ports.PostApi;
import mininet.ports.Repository;

/**
 * Composant PostManager. Port fourni : api (PostApi).
 * Ports requis : friendLookup (FriendApi), store (Repository), emit (EventEmitter).
 */
public class PostManager implements PostApi {

    private final FriendApi friendLookup;
    private final Repository store;
    private final EventEmitter emit;

    public PostManager(FriendApi friendLookup, Repository store, EventEmitter emit) {
        this.friendLookup = friendLookup;
        this.store = store;
        this.emit = emit;
    }

    @Override
    public Post publish(String userId, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Une publication ne peut pas être vide");
        }
        Post post = new Post(UUID.randomUUID().toString(), userId, content.trim());
        store.save("posts", post.id(), post);
        // Fait métier signalé sans attendre de réponse : PostManager ignore qui l'écoute.
        emit.emit(new Event(EventType.PostPublished, userId, friendLookup.listFriends(userId), post.content()));
        return post;
    }

    @Override
    public List<Post> getFeed(String userId) {
        Set<String> friends = new HashSet<>(friendLookup.listFriends(userId));
        List<Post> feed = new ArrayList<>();
        for (Post post : store.<Post>findAll("posts")) {
            if (friends.contains(post.authorId())) {
                feed.add(post);
            }
        }
        Collections.reverse(feed);
        return feed;
    }
}
