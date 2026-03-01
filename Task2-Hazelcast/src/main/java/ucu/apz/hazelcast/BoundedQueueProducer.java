package ucu.apz.hazelcast;

import com.hazelcast.collection.IQueue;

/**
 * П.8 — Bounded Queue: один клієнт-продюсер записує значення 1..100 у чергу.
 * Черга обмежена 10 елементами; при заповненій черзі та відсутності читачів put() блокується.
 */
public class BoundedQueueProducer {

    public static final int MAX_VALUE = 100;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Bounded Queue Producer: запис значень 1.." + MAX_VALUE + " ===\n");

        var hz = ClientConfigFactory.newClient();
        IQueue<Integer> queue = hz.getQueue(ClusterRunner.BOUNDED_QUEUE_NAME);

        for (int i = 1; i <= MAX_VALUE; i++) {
            queue.put(i);
            System.out.println("Producer put: " + i + " (розмір черги: " + queue.size() + ")");
        }

        System.out.println("\nProducer завершено. Всього записано: " + MAX_VALUE);
        hz.shutdown();
    }
}
