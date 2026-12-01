# MiniNet prototype Java du projet ASA

Un élément de la spécification ACME = un élément Java.

## Lancer

```
mvn -q compile exec:java                                          # console interactive
mvn -q compile exec:java "-Dexec.args=--script scenarios/demo.txt"    # exécute un scénario
```

Scénarios (dossier `scenarios/`) : `demo.txt` (parcours complet), `amis.txt` (seuls les amis sont notifiés),
`erreurs.txt` (cas d'erreur).

## Correspondance ACME -> Java

| ACME | Java |
| --- | --- |
| Component ClientUI | `ui/ConsoleClient` |
| Component UserManager / FriendManager / PostManager / MessageService / NotificationService | `component/<nom>/<Nom>` |
| Component Storage | `component/storage/InMemoryStorage` |
| Port fourni (api, repo, inbox, onEvent) | interface de `ports/` implémentée par la classe |
| Port requis (store, userLookup, friendLookup, emit, send, toX) | champ de la classe, typé par une interface de `ports/`, injecté par le constructeur |
| Connector Type ProcCallT | appel direct via une interface (injection dans le constructeur) |
| Connector Type EventT | `connector/EventConnector` |
| Connector Type AsyncT | `connector/AsyncQueueConnector` |
| Attachments | `Main.assemble()` et `Main.main()` |

## Correspondance connecteur par connecteur

| Connecteur ACME | Où dans le code |
| --- | --- |
| pcClientUser, pcClientFriend, pcClientPost, pcClientMessage, pcClientNotif | `Main.main` : arguments de `new ConsoleClient(...)` -> champs `toUser`, `toFriend`, `toPost`, `toMessage`, `toNotif` |
| pcFriendUser | `new FriendManager(userManager, ...)` -> champ `userLookup` |
| pcPostFriend | `new PostManager(friendManager, ...)` -> champ `friendLookup` |
| pcMessageUser | `new MessageService(userManager, ...)` -> champ `userLookup` |
| pcUserStore, pcFriendStore, pcPostStore, pcMessageStore, pcNotifStore | argument `storage` de chaque constructeur -> champ `store` |
| evtPost | `EventConnector evtPost` ; emitter : champ `emit` de PostManager ; listener : `evtPost.addListener(notificationService)` |
| evtMessage | `EventConnector evtMessage` ; emitter : champ `emit` de MessageService ; listener : `evtMessage.addListener(notificationService)` |
| msgQueue | `AsyncQueueConnector msgQueue` ; sender : champ `send` de MessageService ; receiver : `Storage.inbox` (argument du constructeur) |

Seule `Main` connaît les classes concrètes c'est l'implémentation de la section Attachments de l'ACME.
