package org.example.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;

public class MongoConfig {

    private static final String CONNECTION_URI = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "smartbus_db";

    private final MongoClient client;
    private final MongoDatabase database;

    public MongoConfig() {
        this.client = MongoClients.create(CONNECTION_URI);
        this.database = client.getDatabase(DATABASE_NAME);
        criarIndices();
    }

    private void criarIndices() {
        database.getCollection("linhas_onibus")
                .createIndex(Indexes.ascending("numeroLinha"), new IndexOptions().unique(true));
        database.getCollection("linhas_onibus")
                .createIndex(Indexes.text("nomeLinha"));

        database.getCollection("auditoria_paradas")
                .createIndex(Indexes.compoundIndex(
                        Indexes.ascending("numeroLinha"),
                        Indexes.descending("dataHoraReal")
                ));

        database.getCollection("passageiros_linha_dia")
                .createIndex(
                        Indexes.compoundIndex(
                                Indexes.ascending("numeroLinha"),
                                Indexes.ascending("data")
                        ),
                        new IndexOptions().unique(true)
                );
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public void close() {
        client.close();
    }
}