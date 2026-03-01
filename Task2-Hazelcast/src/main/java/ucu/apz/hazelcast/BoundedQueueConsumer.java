package ucu.apz.hazelcast;

import com.hazelcast.collection.IQueue;

public class BoundedQueueConsumer {

    public static void main(String[] args) throws InterruptedException {
        String consumerId = args.length > 0 ? args[0] : "1";
        System.out.println("=== Bounded Queue Consumer " + consumerId + " ===\n");

        var hz = ClientConfigFactory.newClient();
        IQueue<Integer> queue = hz.getQueue(ClusterRunner.BOUNDED_QUEUE_NAME);

        int count = 0;
        while (true) {
            Integer item = queue.take();
            count++;
            System.out.println("Consumer " + consumerId + " took: " + item);
            if (item == BoundedQueueProducer.MAX_VALUE) {
                break;
            }
        }

        System.out.println("\nConsumer " + consumerId + " завершено. Прочитано: " + count);
        hz.shutdown();
    }
}
