package mininet.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import mininet.model.Message;
import mininet.model.Notification;
import mininet.model.Post;
import mininet.model.User;
import mininet.ports.FriendApi;
import mininet.ports.MessageApi;
import mininet.ports.NotificationApi;
import mininet.ports.PostApi;
import mininet.ports.UserApi;

/**
 * Composant Client/UI. Ports requis : toUser, toFriend, toPost, toMessage, toNotif.
 * Il ne fournit rien et ne connaît que les interfaces des ports.
 */
public class ConsoleClient {

    private final UserApi toUser;
    private final FriendApi toFriend;
    private final PostApi toPost;
    private final MessageApi toMessage;
    private final NotificationApi toNotif;
    private final BufferedReader in;
    private final PrintStream out;
    private final boolean echo;

    private String currentUser;

    /** echo = true : recopie chaque commande lue (utile pour exécuter un script). */
    public ConsoleClient(UserApi toUser, FriendApi toFriend, PostApi toPost, MessageApi toMessage,
                         NotificationApi toNotif, BufferedReader in, PrintStream out, boolean echo) {
        this.toUser = toUser;
        this.toFriend = toFriend;
        this.toPost = toPost;
        this.toMessage = toMessage;
        this.toNotif = toNotif;
        this.in = in;
        this.out = out;
        this.echo = echo;
    }

    public void run() throws IOException {
        out.println("MiniNet - tape 'help' pour la liste des commandes.");
        while (true) {
            if (!echo) {
                out.print(prompt());
                out.flush();
            }
            String line = in.readLine();
            if (line == null) {
                break;
            }
            line = line.trim();
            if (line.startsWith("#")) {          // commentaire de script
                if (echo) {
                    out.println(line);
                }
                continue;
            }
            if (line.isEmpty()) {
                continue;
            }
            if (echo) {
                out.println(prompt() + line);
            }
            if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
                break;
            }
            try {
                execute(line);
            } catch (IllegalArgumentException | IllegalStateException e) {
                out.println("Erreur : " + e.getMessage());
            }
        }
        out.println("Au revoir.");
    }

    private String prompt() {
        return "mininet" + (currentUser == null ? "" : "(" + currentUser + ")") + "> ";
    }

    private void execute(String line) {
        String[] head = line.split("\\s+", 2);
        String command = head[0].toLowerCase();
        String args = head.length > 1 ? head[1].trim() : "";
        switch (command) {
            case "help" -> help();
            case "register" -> register(args);
            case "login" -> login(args);
            case "logout" -> logout();
            case "whoami" -> out.println(currentUser == null ? "Non connecté" : "Connecté : " + currentUser);
            case "friend" -> friend(args);
            case "post" -> post(args);
            case "feed" -> feed();
            case "msg" -> msg(args);
            case "inbox" -> inbox();
            case "notifs" -> notifs();
            case "pause" -> pause(args);
            default -> out.println("Commande inconnue : " + command + " (tape 'help')");
        }
    }

    private void help() {
        out.println("Commandes :");
        out.println("  register <nom> <mot_de_passe>   créer un compte");
        out.println("  login <nom> <mot_de_passe>      se connecter");
        out.println("  logout                          se déconnecter");
        out.println("  whoami                          utilisateur connecté");
        out.println("  friend add <nom>                ajouter un ami");
        out.println("  friend remove <nom>             supprimer un ami");
        out.println("  friend list                     lister ses amis");
        out.println("  post <texte>                    publier un message court");
        out.println("  feed                            publications de ses amis");
        out.println("  msg <nom> <texte>               envoyer un message privé");
        out.println("  inbox                           messages privés reçus");
        out.println("  notifs                          notifications");
        out.println("  pause <ms>                      attendre (la livraison des messages est asynchrone)");
        out.println("  quit                            quitter");
    }

    private void register(String args) {
        String[] a = twoArgs(args, "register <nom> <mot_de_passe>");
        toUser.register(a[0], a[1]);
        out.println("Compte créé : " + a[0]);
    }

    private void login(String args) {
        String[] a = twoArgs(args, "login <nom> <mot_de_passe>");
        Optional<User> user = toUser.login(a[0], a[1]);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("identifiants invalides");
        }
        currentUser = user.get().username();
        out.println("Connecté : " + currentUser);
    }

    private void logout() {
        currentUser = null;
        out.println("Déconnecté");
    }

    private void friend(String args) {
        String[] a = args.split("\\s+");
        String action = a[0].toLowerCase();
        switch (action) {
            case "add" -> {
                String friend = requireArg(a, "friend add <nom>");
                toFriend.addFriend(requireLogin(), friend);
                out.println(currentUser + " et " + friend + " sont maintenant amis");
            }
            case "remove" -> {
                String friend = requireArg(a, "friend remove <nom>");
                toFriend.removeFriend(requireLogin(), friend);
                out.println(currentUser + " et " + friend + " ne sont plus amis");
            }
            case "list" -> {
                List<String> friends = toFriend.listFriends(requireLogin());
                out.println("Amis : " + (friends.isEmpty() ? "(aucun)" : String.join(", ", friends)));
            }
            default -> throw new IllegalArgumentException("usage : friend add|remove|list [nom]");
        }
    }

    private void post(String args) {
        toPost.publish(requireLogin(), args);
        out.println("Publié.");
    }

    private void feed() {
        List<Post> feed = toPost.getFeed(requireLogin());
        out.println("Fil d'actualité :");
        if (feed.isEmpty()) {
            out.println("  (vide)");
        }
        for (Post post : feed) {
            out.println("  [" + post.authorId() + "] " + post.content());
        }
    }

    private void msg(String args) {
        String[] a = args.split("\\s+", 2);
        if (a.length < 2 || a[0].isEmpty()) {
            throw new IllegalArgumentException("usage : msg <nom> <texte>");
        }
        toMessage.send(requireLogin(), a[0], a[1]);
        out.println("Message envoyé à " + a[0] + " (livraison asynchrone).");
    }

    private void inbox() {
        List<Message> inbox = toMessage.getInbox(requireLogin());
        out.println("Boîte de réception :");
        if (inbox.isEmpty()) {
            out.println("  (vide)");
        }
        for (Message message : inbox) {
            out.println("  de " + message.fromId() + " : " + message.content());
        }
    }

    private void notifs() {
        List<Notification> notifications = toNotif.getNotifications(requireLogin());
        out.println("Notifications :");
        if (notifications.isEmpty()) {
            out.println("  (aucune)");
        }
        for (Notification notification : notifications) {
            out.println("  - " + notification.text());
        }
    }

    private void pause(String args) {
        try {
            Thread.sleep(Long.parseLong(args));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("usage : pause <millisecondes>");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---- utilitaires ----

    private String requireLogin() {
        if (currentUser == null) {
            throw new IllegalStateException("connecte-toi d'abord (login <nom> <mot_de_passe>)");
        }
        return currentUser;
    }

    private static String[] twoArgs(String args, String usage) {
        String[] a = args.split("\\s+");
        if (a.length != 2 || a[0].isEmpty()) {
            throw new IllegalArgumentException("usage : " + usage);
        }
        return a;
    }

    private static String requireArg(String[] a, String usage) {
        if (a.length < 2 || a[1].isEmpty()) {
            throw new IllegalArgumentException("usage : " + usage);
        }
        return a[1];
    }
}
