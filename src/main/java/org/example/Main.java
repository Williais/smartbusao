package org.example;

import org.example.cli.TerminalMenu;
import org.example.config.MongoConfig;
import org.example.config.RiakConfig;
import org.example.repository.AuditoriaParadaRepository;
import org.example.repository.LinhaOnibusRepository;
import org.example.repository.PassageirosLinhaDiaRepository;
import org.example.repository.TelemetriaOnibusRepository;
import org.example.repository.mongo.MongoAuditoriaParadaRepository;
import org.example.repository.mongo.MongoLinhaOnibusRepository;
import org.example.repository.mongo.MongoPassageirosLinhaDiaRepository;
import org.example.repository.riak.RiakTelemetriaOnibusRepository;
import org.example.service.AuditoriaService;
import org.example.service.LinhaOnibusService;
import org.example.service.TelemetriaService;

public class Main {

    public static void main(String[] args) {
        MongoConfig mongoConfig = new MongoConfig();
        RiakConfig riakConfig = new RiakConfig();

        try {
            LinhaOnibusRepository linhaRepo = new MongoLinhaOnibusRepository(mongoConfig.getDatabase());
            AuditoriaParadaRepository auditoriaRepo = new MongoAuditoriaParadaRepository(mongoConfig.getDatabase());
            PassageirosLinhaDiaRepository passageirosRepo = new MongoPassageirosLinhaDiaRepository(mongoConfig.getDatabase());
            TelemetriaOnibusRepository telemetriaRepo = new RiakTelemetriaOnibusRepository(riakConfig.getClient());

            LinhaOnibusService linhaService = new LinhaOnibusService(linhaRepo);
            AuditoriaService auditoriaService = new AuditoriaService(auditoriaRepo, linhaRepo);
            TelemetriaService telemetriaService = new TelemetriaService(telemetriaRepo, passageirosRepo, linhaRepo);

            TerminalMenu menu = new TerminalMenu(linhaService, auditoriaService, telemetriaService);
            menu.iniciar();
        } finally {
            riakConfig.close();
            mongoConfig.close();
        }
    }
}