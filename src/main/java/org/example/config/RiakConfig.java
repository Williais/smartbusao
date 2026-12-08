package org.example.config;

import com.basho.riak.client.api.RiakClient;

import java.net.UnknownHostException;

public class RiakConfig {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8087;

    private final RiakClient client;

    public RiakConfig() {
        try {
            this.client = RiakClient.newClient(PORT, HOST);
        } catch (UnknownHostException e) {
            throw new RuntimeException("Erro ao conectar ao Riak KV em " + HOST + ":" + PORT, e);
        }
    }

    public RiakClient getClient() {
        return client;
    }

    public void close() {
        client.shutdown();
    }
}