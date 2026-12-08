package org.example.repository.riak;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.basho.riak.client.api.RiakClient;
import com.basho.riak.client.api.cap.Quorum;
import com.basho.riak.client.api.commands.kv.FetchValue;
import com.basho.riak.client.api.commands.kv.StoreValue;
import com.basho.riak.client.core.query.Location;
import com.basho.riak.client.core.query.Namespace;
import com.basho.riak.client.core.query.RiakObject;
import com.basho.riak.client.core.util.BinaryValue;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.model.TelemetriaOnibus;
import org.example.repository.TelemetriaOnibusRepository;

import java.util.Optional;

public class RiakTelemetriaOnibusRepository implements TelemetriaOnibusRepository {

    private static final Namespace NAMESPACE = new Namespace("telemetria_onibus");

    private final RiakClient client;
    private final ObjectMapper objectMapper;

    public RiakTelemetriaOnibusRepository(RiakClient client) {
        this.client = client;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public void salvar(TelemetriaOnibus telemetria) {
        try {
            String json = objectMapper.writeValueAsString(telemetria);
            Location location = new Location(NAMESPACE, telemetria.getIdOnibus());

            RiakObject riakObject = new RiakObject()
                    .setContentType("application/json")
                    .setValue(BinaryValue.create(json));

            StoreValue storeOp = new StoreValue.Builder(riakObject)
                    .withLocation(location)
                    .withOption(StoreValue.Option.W, Quorum.oneQuorum())
                    .build();

            client.execute(storeOp);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar telemetria no Riak KV", e);
        }
    }

    @Override
    public Optional<TelemetriaOnibus> buscarPorOnibus(String idOnibus) {
        try {
            Location location = new Location(NAMESPACE, idOnibus);
            FetchValue fetchOp = new FetchValue.Builder(location)
                    .withOption(FetchValue.Option.R, Quorum.oneQuorum())
                    .build();

            FetchValue.Response response = client.execute(fetchOp);
            if (response.isNotFound()) {
                return Optional.empty();
            }

            RiakObject obj = response.getValue(RiakObject.class);
            if (obj == null || obj.getValue() == null) {
                return Optional.empty();
            }

            TelemetriaOnibus telemetria = objectMapper.readValue(
                    obj.getValue().toStringUtf8(),
                    TelemetriaOnibus.class
            );
            return Optional.of(telemetria);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar telemetria no Riak KV", e);
        }
    }
}