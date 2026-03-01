package ucu.apz.hazelcast;

import com.hazelcast.config.Config;
import com.hazelcast.config.QueueConfig;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;

import java.util.concurrent.CountDownLatch;

/**
 * Запуск 3 нод Hazelcast в одному JVM (embedded cluster).
 * Кластер на портах 5701, 5702, 5703.
 * Bounded queue "bounded-queue" з max-size 10 налаштовується в конфігурації.
 */
public class ClusterRunner {

    public static final String CLUSTER_NAME = "dev";
    public static final String BOUNDED_QUEUE_NAME = "bounded-queue";
    public static final int BOUNDED_QUEUE_MAX_SIZE = 10;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Запуск кластера Hazelcast (3 ноди) ===\n");

        Config config1 = createMemberConfig(5701);
        Config config2 = createMemberConfig(5702);
        Config config3 = createMemberConfig(5703);

        HazelcastInstance hz1 = Hazelcast.newHazelcastInstance(config1);
        System.out.println("Нода 1 запущена: " + hz1.getCluster().getLocalMember().getAddress());

        HazelcastInstance hz2 = Hazelcast.newHazelcastInstance(config2);
        System.out.println("Нода 2 запущена: " + hz2.getCluster().getLocalMember().getAddress());

        HazelcastInstance hz3 = Hazelcast.newHazelcastInstance(config3);
        System.out.println("Нода 3 запущена: " + hz3.getCluster().getLocalMember().getAddress());

        System.out.println("\nКластер активний. Членів: " + hz1.getCluster().getMembers().size());
        System.out.println("Підключіть клієнти до: localhost:5701, localhost:5702, localhost:5703");
        System.out.println("Натисніть Enter для завершення...\n");

        CountDownLatch latch = new CountDownLatch(1);
        new Thread(() -> {
            try {
                System.in.read();
            } catch (Exception ignored) {
            }
            latch.countDown();
        }).start();
        latch.await();

        hz1.shutdown();
        hz2.shutdown();
        hz3.shutdown();
    }

    static Config createMemberConfig(int port) {
        Config config = new Config();
        config.setClusterName(CLUSTER_NAME);
        config.getNetworkConfig().setPort(port);
        // REST API вимкнено: клієнти підключаються за протоколом Hazelcast (не HTTP).
        // Не відкривайте http://localhost:5701 у браузері — для моніторингу використовуйте Management Center.
        config.getNetworkConfig().getJoin().getMulticastConfig().setEnabled(false);
        config.getNetworkConfig().getJoin().getTcpIpConfig()
                .setEnabled(true)
                .addMember("127.0.0.1:5701")
                .addMember("127.0.0.1:5702")
                .addMember("127.0.0.1:5703");

        // Bounded queue на 10 елементів (п.8 завдання)
        QueueConfig queueConfig = new QueueConfig();
        queueConfig.setName(BOUNDED_QUEUE_NAME);
        queueConfig.setMaxSize(BOUNDED_QUEUE_MAX_SIZE);
        config.addQueueConfig(queueConfig);

        return config;
    }
}
