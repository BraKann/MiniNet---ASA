package mininet.component.friend;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mininet.ports.FriendApi;
import mininet.ports.Repository;
import mininet.ports.UserApi;

/**
 * Composant FriendManager. Port fourni : api (FriendApi).
 * Ports requis : userLookup (UserApi) et store (Repository).
 */
public class FriendManager implements FriendApi {

    private final UserApi userLookup;
    private final Repository store;

    public FriendManager(UserApi userLookup, Repository store) {
        this.userLookup = userLookup;
        this.store = store;
    }

    @Override
    public void addFriend(String userId, String friendId) {
        if (userId.equals(friendId)) {
            throw new IllegalArgumentException("Impossible de s'ajouter soi-même");
        }
        requireUser(userId);
        requireUser(friendId);
        link(userId, friendId);
        link(friendId, userId);
    }

    @Override
    public void removeFriend(String userId, String friendId) {
        requireUser(userId);
        requireUser(friendId);
        unlink(userId, friendId);
        unlink(friendId, userId);
    }

    @Override
    public List<String> listFriends(String userId) {
        Optional<List<String>> friends = store.find("friends", userId);
        return friends.orElse(List.of());
    }

    private void requireUser(String userId) {
        userLookup.getUser(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur inconnu : " + userId));
    }

    private void link(String from, String to) {
        List<String> friends = new ArrayList<>(listFriends(from));
        if (!friends.contains(to)) {
            friends.add(to);
            store.save("friends", from, List.copyOf(friends));
        }
    }

    private void unlink(String from, String to) {
        List<String> friends = new ArrayList<>(listFriends(from));
        if (friends.remove(to)) {
            store.save("friends", from, List.copyOf(friends));
        }
    }
}
