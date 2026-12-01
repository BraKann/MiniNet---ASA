package mininet.component.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import mininet.model.User;
import mininet.ports.Repository;
import mininet.ports.UserApi;

/**
 * Composant UserManager. Port fourni : api (UserApi). Port requis : store (Repository).
 */
public class UserManager implements UserApi {

    private final Repository store;

    public UserManager(Repository store) {
        this.store = store;
    }

    @Override
    public User register(String username, String password) {
        if (username == null || !username.matches("[A-Za-z0-9_]{2,20}")) {
            throw new IllegalArgumentException("Nom invalide (2 à 20 caractères : lettres, chiffres, _)");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Mot de passe trop court (4 caractères minimum)");
        }
        if (store.find("users", username).isPresent()) {
            throw new IllegalArgumentException("Nom d'utilisateur déjà pris : " + username);
        }
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        User user = new User(username, hash(salt, password), salt);
        store.save("users", username, user);
        return user;
    }

    @Override
    public Optional<User> login(String username, String password) {
        Optional<User> found = getUser(username);
        if (found.isEmpty() || password == null) {
            return Optional.empty();
        }
        User user = found.get();
        byte[] expected = user.passwordHash().getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(user.salt(), password).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual) ? found : Optional.empty();
    }

    @Override
    public Optional<User> getUser(String userId) {
        return store.find("users", userId);
    }

    /** SHA-256 du mot de passe, salé. */
    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Base64.getDecoder().decode(salt));
            return Base64.getEncoder().encodeToString(digest.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
