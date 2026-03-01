package ucu.apz.hazelcast;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;

public final class ClientConfigFactory {

    private ClientConfigFactory() {
    }

    public static ClientConfig createClientConfig() {
        ClientConfig config = new ClientConfig();
        config.setClusterName(ClusterRunner.CLUSTER_NAME);
        config.getNetworkConfig().addAddress("127.0.0.1:5701", "127.0.0.1:5702", "127.0.0.1:5703");
        return config;
    }

    public static HazelcastInstance newClient() {
        return HazelcastClient.newHazelcastClient(createClientConfig());
    }
}
