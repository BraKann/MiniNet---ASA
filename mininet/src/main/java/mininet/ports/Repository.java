package mininet.ports;

import java.util.List;
import java.util.Optional;

/** Port fourni : Storage.repo (rôle callee du connecteur ProcCallT). */
public interface Repository {
    <T> void save(String collection, String key, T value);

    <T> Optional<T> find(String collection, String key);

    /** Toutes les valeurs d'une collection, dans l'ordre d'insertion. */
    <T> List<T> findAll(String collection);

    void delete(String collection, String key);
}
