package mininet.ports;

import java.util.Optional;
import mininet.model.User;

/** Port fourni : UserManager.api */
public interface UserApi {
    User register(String username, String password);

    Optional<User> login(String username, String password);

    Optional<User> getUser(String userId);
}
