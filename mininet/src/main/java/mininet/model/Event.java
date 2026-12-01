package mininet.model;

import java.util.List;

/**
 * Un fait métier. L'émetteur connaît les destinataires : NotificationService
 * n'a donc besoin d'aucun autre composant (il ne requiert que Storage).
 */
public record Event(EventType type, String actorId, List<String> recipientIds, String payload) {}
