package mininet.model;

/** Un utilisateur. Le nom d'utilisateur sert d'identifiant. */
public record User(String username, String passwordHash, String salt) {}
