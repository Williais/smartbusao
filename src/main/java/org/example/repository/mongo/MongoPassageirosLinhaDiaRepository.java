package org.example.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.example.model.PassageirosLinhaDia;
import org.example.repository.PassageirosLinhaDiaRepository;

import java.time.LocalDate;
import java.util.Optional;

public class MongoPassageirosLinhaDiaRepository implements PassageirosLinhaDiaRepository {

    private final MongoCollection<Document> collection;

    public MongoPassageirosLinhaDiaRepository(MongoDatabase database) {
        this.collection = database.getCollection("passageiros_linha_dia");
    }

    @Override
    public void incrementarEntradas(String numeroLinha, LocalDate data, int quantidade) {
        collection.updateOne(
                Filters.and(
                        Filters.eq("numeroLinha", numeroLinha),
                        Filters.eq("data", data.toString())
                ),
                Updates.combine(
                        Updates.setOnInsert("numeroLinha", numeroLinha),
                        Updates.setOnInsert("data", data.toString()),
                        Updates.inc("totalEntradas", (long) quantidade)
                ),
                new UpdateOptions().upsert(true)
        );
    }

    @Override
    public Optional<PassageirosLinhaDia> buscarTotalPorLinhaEData(String numeroLinha, LocalDate data) {
        Document doc = collection.find(
                Filters.and(
                        Filters.eq("numeroLinha", numeroLinha),
                        Filters.eq("data", data.toString())
                )
        ).first();

        if (doc == null) {
            return Optional.empty();
        }

        Number total = doc.get("totalEntradas", Number.class);
        return Optional.of(new PassageirosLinhaDia(
                doc.getString("numeroLinha"),
                LocalDate.parse(doc.getString("data")),
                total != null ? total.longValue() : 0L
        ));
    }
}