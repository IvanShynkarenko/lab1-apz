package ucu.apz.hazelcast;

import com.hazelcast.map.IMap;

/**
 * П.3 — Демонстрація Distributed Map:
 * - створення мапи "capitals"
 * - запис 1000 значень з ключами 0..999
 * Розподіл ключів по нодах можна переглянути в Management Center.
 */
public class DistributedMapDemo {

    public static final String MAP_NAME = "capitals";
    public static final int ENTRY_COUNT = 1000;

    public static void main(String[] args) {
        System.out.println("=== Distributed Map Demo: запис " + ENTRY_COUNT + " значень ===\n");

        var hz = ClientConfigFactory.newClient();
        try {
            IMap<String, String> map = hz.getMap(MAP_NAME);
            map.clear();

            for (int i = 0; i < ENTRY_COUNT; i++) {
                map.put(String.valueOf(i), "Value-" + i);
            }

            System.out.println("Записано " + map.size() + " записів у мапу '" + MAP_NAME + "'");
            System.out.println("Ключі: 0 .. " + (ENTRY_COUNT - 1));
            System.out.println("\nРозподіл по нодах переглядайте в Hazelcast Management Center.");
            System.out.println("При відключенні нод (1, 2 послідовно, 2 одночасно) спостерігайте міграцію партицій.");
        } finally {
            hz.shutdown();
        }
    }
}
