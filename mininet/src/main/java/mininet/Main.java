package mininet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import mininet.component.friend.FriendManager;
import mininet.component.message.MessageService;
import mininet.component.notification.NotificationService;
import mininet.component.post.PostManager;
import mininet.component.storage.InMemoryStorage;
import mininet.component.user.UserManager;
import mininet.connector.AsyncQueueConnector;
import mininet.connector.EventConnector;
import mininet.ports.FriendApi;
import mininet.ports.MessageApi;
import mininet.ports.NotificationApi;
import mininet.ports.PostApi;
import mininet.ports.UserApi;
import mininet.ui.ConsoleClient;

/**
 * Configuration : instancie les composants et les connecteurs, puis fait les attachements.
 * Elle se lit comme la section Attachments de la spécification ACME.
 * C'est la seule classe qui connaît les classes concrètes des composants.
 */
public final class Main {

    /** Les ports exposés par l'assemblage (utilisés par le client console et par les tests). */
    public record Assembly(UserApi user, FriendApi friend, PostApi post, MessageApi message,
                           NotificationApi notification, AsyncQueueConnector queue) {}

    public static Assembly assemble() {
        // --- Composants sans dépendance ---
        InMemoryStorage storage = new InMemoryStorage();

        // --- Connecteurs ---
        EventConnector evtPost = new EventConnector();
        EventConnector evtMessage = new EventConnector();
        AsyncQueueConnector msgQueue = new AsyncQueueConnector(storage);      // msgQueue.receiver = Storage.inbox

        // --- Composants (chaque argument du constructeur est un attachement) ---
        UserManager userManager = new UserManager(storage);                                  // pcUserStore
        FriendManager friendManager = new FriendManager(userManager, storage);               // pcFriendUser, pcFriendStore
        PostManager postManager = new PostManager(friendManager, storage, evtPost);          // pcPostFriend, pcPostStore, evtPost.emitter
        MessageService messageService = new MessageService(userManager, storage, evtMessage, msgQueue);
                                                                                             // pcMessageUser, pcMessageStore, evtMessage.emitter, msgQueue.sender
        NotificationService notificationService = new NotificationService(storage);          // pcNotifStore

        // --- Attachements des rôles listener ---
        evtPost.addListener(notificationService);                                            // evtPost.listener
        evtMessage.addListener(notificationService);                                         // evtMessage.listener

        return new Assembly(userManager, friendManager, postManager, messageService,
                notificationService, msgQueue);
    }

    public static void main(String[] args) throws IOException {
        Assembly app = assemble();

        BufferedReader in;
        boolean echo = false;
        if (args.length == 2 && args[0].equals("--script")) {
            in = Files.newBufferedReader(Path.of(args[1]));   // exécute un fichier de commandes
            echo = true;
        } else {
            in = new BufferedReader(new InputStreamReader(System.in));
        }

        // Attachements du Client/UI : toUser, toFriend, toPost, toMessage, toNotif (pcClient*)
        ConsoleClient client = new ConsoleClient(app.user(), app.friend(), app.post(),
                app.message(), app.notification(), in, System.out, echo);
        client.run();
    }

    private Main() {}
}
