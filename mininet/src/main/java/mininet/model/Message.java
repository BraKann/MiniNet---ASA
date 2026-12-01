package mininet.model;

/** Un message privé. */
public record Message(String id, String fromId, String toId, String content) {}
