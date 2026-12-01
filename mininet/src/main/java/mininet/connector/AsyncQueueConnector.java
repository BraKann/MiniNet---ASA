package mininet.connector;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import mininet.model.Message;
import mininet.ports.Inbox;
import mininet.ports.QueueSender;

/**
 * Connecteur de type AsyncT. Rôles : sender (QueueSender) et receiver (Inbox).
 * Le message est déposé dans une file, puis livré plus tard par un thread consommateur.
 */
public class AsyncQueueConnector implements QueueSender {

    private final BlockingQueue<Message> queue = new LinkedBlockingQueue<>();
    private final AtomicInteger pending = new AtomicInteger();

    /** Attachement du rôle receiver : le consommateur dépose dans Storage.inbox. */
    public AsyncQueueConnector(Inbox receiver) {
        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    Message message = queue.take();
                    try {
                        receiver.deliver(message);
                    } finally {
                        pending.decrementAndGet();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "msg-queue-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }

    /** Rôle sender : dépôt immédiat, sans attendre la livraison. */
    @Override
    public void send(Message message) {
        pending.incrementAndGet();
        queue.add(message);
    }

    /** Attend que la file soit vide (utile pour les tests). */
    public boolean flush(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (pending.get() > 0) {
            if (System.currentTimeMillis() > deadline) {
                return false;
            }
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return true;
    }
}
