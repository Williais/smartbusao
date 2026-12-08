package org.example.service;

import org.example.model.Coordenada;
import org.example.model.LinhaOnibus;
import org.example.model.ParadaProgramada;
import org.example.model.RegistroAuditoriaParada;
import org.example.repository.AuditoriaParadaRepository;
import org.example.repository.LinhaOnibusRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AuditoriaService {

    private final AuditoriaParadaRepository auditoriaRepository;
    private final LinhaOnibusRepository linhaRepository;

    public AuditoriaService(AuditoriaParadaRepository auditoriaRepository, LinhaOnibusRepository linhaRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.linhaRepository = linhaRepository;
    }

    public void registrarParada(String numeroLinha, String idOnibus, String codigoParada,
                                Coordenada localizacao, LocalDateTime dataHoraReal) {
        LinhaOnibus linha = linhaRepository.buscarPorNumero(numeroLinha)
                .orElseThrow(() -> new IllegalArgumentException("Linha não encontrada: " + numeroLinha));

        if (!linha.getIdsOnibus().contains(idOnibus)) {
            throw new IllegalArgumentException("Ônibus " + idOnibus + " não pertence à linha " + numeroLinha);
        }

        RegistroAuditoriaParada registro = new RegistroAuditoriaParada(
                null, numeroLinha, idOnibus, codigoParada, localizacao, dataHoraReal
        );
        auditoriaRepository.registrarParada(registro);
    }

    public List<String> gerarRelatorioCumprimento(String numeroLinha, LocalDate data) {
        LinhaOnibus linha = linhaRepository.buscarPorNumero(numeroLinha)
                .orElseThrow(() -> new IllegalArgumentException("Linha não encontrada: " + numeroLinha));

        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(23, 59, 59);
        List<RegistroAuditoriaParada> registros = auditoriaRepository.buscarPorLinhaEPeriodo(numeroLinha, inicio, fim);

        List<String> relatorio = new ArrayList<>();
        for (RegistroAuditoriaParada reg : registros) {
            ParadaProgramada parada = linha.getParadas().stream()
                    .filter(p -> p.getCodigoParada().equalsIgnoreCase(reg.getCodigoParada()))
                    .findFirst()
                    .orElse(null);

            String status = "Parada não programada na linha";
            if (parada != null && !parada.getHorariosPrevistos().isEmpty()) {
                LocalTime horaReal = reg.getDataHoraReal().toLocalTime();
                long menorDiferenca = Long.MAX_VALUE;
                String horarioMaisProximo = "";

                for (String hStr : parada.getHorariosPrevistos()) {
                    LocalTime previsto = LocalTime.parse(hStr);
                    long diff = Duration.between(previsto, horaReal).toMinutes();
                    if (Math.abs(diff) < Math.abs(menorDiferenca)) {
                        menorDiferenca = diff;
                        horarioMaisProximo = hStr;
                    }
                }

                if (menorDiferenca == 0) {
                    status = "NO HORÁRIO (previsto " + horarioMaisProximo + ")";
                } else if (menorDiferenca > 0) {
                    status = "ATRASADO " + menorDiferenca + " min (previsto " + horarioMaisProximo + ")";
                } else {
                    status = "ADIANTADO " + Math.abs(menorDiferenca) + " min (previsto " + horarioMaisProximo + ")";
                }
            }

            relatorio.add(String.format(
                    "[%s] Ônibus %s | Parada %s | Local %s -> %s",
                    reg.getDataHoraReal().toLocalTime(),
                    reg.getIdOnibus(),
                    reg.getCodigoParada(),
                    reg.getLocalizacaoDetectada(),
                    status
            ));
        }

        return relatorio;
    }
}