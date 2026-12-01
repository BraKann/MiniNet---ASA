package mininet.ports;

import java.util.List;

/** Port fourni : FriendManager.api (l'amitié est réciproque). */
public interface FriendApi {
    void addFriend(String userId, String friendId);

    void removeFriend(String userId, String friendId);

    List<String> listFriends(String userId);
}
