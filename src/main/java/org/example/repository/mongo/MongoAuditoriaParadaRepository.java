package org.example.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.example.model.Coordenada;
import org.example.model.RegistroAuditoriaParada;
import org.example.repository.AuditoriaParadaRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class MongoAuditoriaParadaRepository implements AuditoriaParadaRepository {

    private final MongoCollection<Document> collection;

    public MongoAuditoriaParadaRepository(MongoDatabase database) {
        this.collection = database.getCollection("auditoria_paradas");
    }

    @Override
    public void registrarParada(RegistroAuditoriaParada registro) {
        String id = registro.getId() != null ? registro.getId() : UUID.randomUUID().toString();
        Document coordDoc = new Document("latitude", registro.getLocalizacaoDetectada().getLatitude())
                .append("longitude", registro.getLocalizacaoDetectada().getLongitude());

        Document doc = new Document("_id", id)
                .append("numeroLinha", registro.getNumeroLinha())
                .append("idOnibus", registro.getIdOnibus())
                .append("codigoParada", registro.getCodigoParada())
                .append("localizacaoDetectada", coordDoc)
                .append("dataHoraReal", Date.from(registro.getDataHoraReal().toInstant(ZoneOffset.UTC)));

        collection.insertOne(doc);
    }

    @Override
    public List<RegistroAuditoriaParada> buscarPorLinhaEPeriodo(String numeroLinha, LocalDateTime inicio, LocalDateTime fim) {
        Date dataInicio = Date.from(inicio.toInstant(ZoneOffset.UTC));
        Date dataFim = Date.from(fim.toInstant(ZoneOffset.UTC));

        List<RegistroAuditoriaParada> registros = new ArrayList<>();
        for (Document doc : collection.find(Filters.and(
                Filters.eq("numeroLinha", numeroLinha),
                Filters.gte("dataHoraReal", dataInicio),
                Filters.lte("dataHoraReal", dataFim)
        )).sort(Sorts.ascending("dataHoraReal"))) {
            Document cDoc = doc.get("localizacaoDetectada", Document.class);
            Coordenada coord = new Coordenada(
                    cDoc.getDouble("latitude"),
                    cDoc.getDouble("longitude")
            );
            Date dataReal = doc.getDate("dataHoraReal");
            LocalDateTime ldt = LocalDateTime.ofInstant(dataReal.toInstant(), ZoneOffset.UTC);

            registros.add(new RegistroAuditoriaParada(
                    doc.getString("_id"),
                    doc.getString("numeroLinha"),
                    doc.getString("idOnibus"),
                    doc.getString("codigoParada"),
                    coord,
                    ldt
            ));
        }
        return registros;
    }
}