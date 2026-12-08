package org.example.service;

import org.example.model.Coordenada;
import org.example.model.LinhaOnibus;
import org.example.model.PassageirosLinhaDia;
import org.example.model.TelemetriaOnibus;
import org.example.repository.LinhaOnibusRepository;
import org.example.repository.PassageirosLinhaDiaRepository;
import org.example.repository.TelemetriaOnibusRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public class TelemetriaService {

    private final TelemetriaOnibusRepository telemetriaRepository;
    private final PassageirosLinhaDiaRepository passageirosRepository;
    private final LinhaOnibusRepository linhaRepository;

    public TelemetriaService(TelemetriaOnibusRepository telemetriaRepository,
                             PassageirosLinhaDiaRepository passageirosRepository,
                             LinhaOnibusRepository linhaRepository) {
        this.telemetriaRepository = telemetriaRepository;
        this.passageirosRepository = passageirosRepository;
        this.linhaRepository = linhaRepository;
    }

    public TelemetriaOnibus atualizarTelemetria(String idOnibus, String numeroLinha,
                                                Coordenada novaPosicao, int novasEntradas, int novasSaidas) {
        LinhaOnibus linha = linhaRepository.buscarPorNumero(numeroLinha)
                .orElseThrow(() -> new IllegalArgumentException("Linha não encontrada: " + numeroLinha));

        if (!linha.getIdsOnibus().contains(idOnibus)) {
            throw new IllegalArgumentException("Ônibus " + idOnibus + " não pertence à linha " + numeroLinha);
        }

        LocalDate hoje = LocalDate.now();
        Optional<TelemetriaOnibus> existenteOpt = telemetriaRepository.buscarPorOnibus(idOnibus);

        int totalEntradasHoje = novasEntradas;
        int totalSaidasHoje = novasSaidas;

        if (existenteOpt.isPresent() && hoje.equals(existenteOpt.get().getDataReferencia())) {
            totalEntradasHoje += existenteOpt.get().getEntraramHoje();
            totalSaidasHoje += existenteOpt.get().getSairamHoje();
        }

        TelemetriaOnibus atualizada = new TelemetriaOnibus(
                idOnibus,
                numeroLinha,
                novaPosicao,
                totalEntradasHoje,
                totalSaidasHoje,
                hoje,
                Instant.now()
        );

        telemetriaRepository.salvar(atualizada);

        if (novasEntradas > 0) {
            passageirosRepository.incrementarEntradas(numeroLinha, hoje, novasEntradas);
        }

        return atualizada;
    }

    public Optional<TelemetriaOnibus> consultarTelemetria(String idOnibus) {
        return telemetriaRepository.buscarPorOnibus(idOnibus);
    }

    public Optional<PassageirosLinhaDia> consultarPassageirosLinhaDia(String numeroLinha, LocalDate data) {
        return passageirosRepository.buscarTotalPorLinhaEData(numeroLinha, data);
    }
}