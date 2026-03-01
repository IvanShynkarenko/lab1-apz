package ucu.apz.hazelcast;

import com.hazelcast.map.IMap;

public class MapIncrementDemo {

    public static final String MAP_NAME = "increment-map";
    public static final String KEY = "key";
    public static final int ITERATIONS = 10_000;
    public static final int CLIENT_COUNT = 3;
    public static final int START_DELAY_SEC = 12;

    public enum Mode {
        NO_LOCK,
        PESSIMISTIC,
        OPTIMISTIC
    }

    public static void main(String[] args) throws InterruptedException {
        String modeStr = args.length > 0 ? args[0] : "NO_LOCK";
        int clientId = args.length > 1 ? Integer.parseInt(args[1]) : 0;
        Mode mode = Mode.valueOf(modeStr.toUpperCase());

        var hz = ClientConfigFactory.newClient();
        IMap<String, Integer> map = hz.getMap(MAP_NAME);

        if (clientId == 0) {
            map.clear();
            map.put(KEY, 0);
            System.out.println("Клієнт 0: мапу очищено, key=0. Запустіть клієнти 1 і 2 протягом " + START_DELAY_SEC + " сек.");
        }

        System.out.println("Клієнт " + clientId + ": очікування " + START_DELAY_SEC + " сек перед стартом...");
        Thread.sleep(START_DELAY_SEC * 1000L);

        long startNanos = System.nanoTime();
        runIncrement(map, mode);
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        System.out.println("Клієнт " + clientId + " (" + mode + ") завершено за " + elapsedMs + " мс");

        if (clientId == 0) {
            Thread.sleep(25000);
            int finalValue = map.get(KEY);
            System.out.println("\n=== Підсумок (" + mode + ") ===");
            System.out.println("Кінцеве значення для ключа '" + KEY + "': " + finalValue);
            System.out.println("Очікувалось при коректній синхронізації: " + (CLIENT_COUNT * ITERATIONS));
        }

        hz.shutdown();
    }

    private static void runIncrement(IMap<String, Integer> map, Mode mode) {
        switch (mode) {
            case NO_LOCK -> noLockIncrement(map);
            case PESSIMISTIC -> pessimisticIncrement(map);
            case OPTIMISTIC -> optimisticIncrement(map);
        }
    }

    private static void noLockIncrement(IMap<String, Integer> map) {
        for (int k = 0; k < ITERATIONS; k++) {
            Integer value = map.get(KEY);
            if (value == null) value = 0;
            map.put(KEY, value + 1);
        }
    }

    private static void pessimisticIncrement(IMap<String, Integer> map) {
        for (int k = 0; k < ITERATIONS; k++) {
            map.lock(KEY);
            try {
                Integer value = map.get(KEY);
                if (value == null) value = 0;
                map.put(KEY, value + 1);
            } finally {
                map.unlock(KEY);
            }
        }
    }

    private static void optimisticIncrement(IMap<String, Integer> map) {
        for (int k = 0; k < ITERATIONS; k++) {
            boolean updated;
            do {
                Integer oldValue = map.get(KEY);
                if (oldValue == null) oldValue = 0;
                int newValue = oldValue + 1;
                updated = map.replace(KEY, oldValue, newValue);
            } while (!updated);
        }
    }

}
