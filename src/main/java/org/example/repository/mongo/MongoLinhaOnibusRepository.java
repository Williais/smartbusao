package org.example.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import org.example.model.Coordenada;
import org.example.model.LinhaOnibus;
import org.example.model.ParadaProgramada;
import org.example.repository.LinhaOnibusRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class MongoLinhaOnibusRepository implements LinhaOnibusRepository {

    private final MongoCollection<Document> collection;

    public MongoLinhaOnibusRepository(MongoDatabase database) {
        this.collection = database.getCollection("linhas_onibus");
    }

    @Override
    public void salvar(LinhaOnibus linha) {
        collection.replaceOne(
                Filters.eq("numeroLinha", linha.getNumeroLinha()),
                toDocument(linha),
                new ReplaceOptions().upsert(true)
        );
    }

    @Override
    public void atualizar(LinhaOnibus linha) {
        collection.replaceOne(
                Filters.eq("numeroLinha", linha.getNumeroLinha()),
                toDocument(linha)
        );
    }

    @Override
    public Optional<LinhaOnibus> buscarPorNumero(String numeroLinha) {
        Document doc = collection.find(Filters.eq("numeroLinha", numeroLinha)).first();
        return doc != null ? Optional.of(fromDocument(doc)) : Optional.empty();
    }

    @Override
    public List<LinhaOnibus> buscarPorNome(String trechoNome) {
        List<LinhaOnibus> resultado = new ArrayList<>();
        Pattern regex = Pattern.compile(Pattern.quote(trechoNome), Pattern.CASE_INSENSITIVE);
        for (Document doc : collection.find(Filters.regex("nomeLinha", regex))) {
            resultado.add(fromDocument(doc));
        }
        return resultado;
    }

    private Document toDocument(LinhaOnibus linha) {
        List<Document> paradasDocs = new ArrayList<>();
        for (ParadaProgramada p : linha.getParadas()) {
            Document coordDoc = new Document("latitude", p.getLocalizacao().getLatitude())
                    .append("longitude", p.getLocalizacao().getLongitude());
            paradasDocs.add(new Document("codigoParada", p.getCodigoParada())
                    .append("nomeParada", p.getNomeParada())
                    .append("localizacao", coordDoc)
                    .append("horariosPrevistos", p.getHorariosPrevistos()));
        }

        return new Document("numeroLinha", linha.getNumeroLinha())
                .append("nomeLinha", linha.getNomeLinha())
                .append("idsOnibus", linha.getIdsOnibus())
                .append("paradas", paradasDocs);
    }


    private LinhaOnibus fromDocument(Document doc) {
        List<String> idsOnibus = doc.getList("idsOnibus", String.class, new ArrayList<>());
        List<Document> paradasDocs = doc.getList("paradas", Document.class, new ArrayList<>());
        List<ParadaProgramada> paradas = new ArrayList<>();

        for (Document pDoc : paradasDocs) {
            Document cDoc = pDoc.get("localizacao", Document.class);
            Coordenada coord = new Coordenada(
                    cDoc.getDouble("latitude"),
                    cDoc.getDouble("longitude")
            );
            List<String> horarios = pDoc.getList("horariosPrevistos", String.class, new ArrayList<>());
            paradas.add(new ParadaProgramada(
                    pDoc.getString("codigoParada"),
                    pDoc.getString("nomeParada"),
                    coord,
                    horarios
            ));
        }

        return new LinhaOnibus(
                doc.getString("numeroLinha"),
                doc.getString("nomeLinha"),
                idsOnibus,
                paradas
        );
    }
}