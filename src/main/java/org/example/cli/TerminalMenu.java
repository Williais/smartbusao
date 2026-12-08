package org.example.cli;

import org.example.model.Coordenada;
import org.example.model.LinhaOnibus;
import org.example.model.ParadaProgramada;
import org.example.model.PassageirosLinhaDia;
import org.example.model.TelemetriaOnibus;
import org.example.service.AuditoriaService;
import org.example.service.LinhaOnibusService;
import org.example.service.TelemetriaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class TerminalMenu {

    private final LinhaOnibusService linhaService;
    private final AuditoriaService auditoriaService;
    private final TelemetriaService telemetriaService;
    private final Scanner scanner;

    public TerminalMenu(LinhaOnibusService linhaService,
                        AuditoriaService auditoriaService,
                        TelemetriaService telemetriaService) {
        this.linhaService = linhaService;
        this.auditoriaService = auditoriaService;
        this.telemetriaService = telemetriaService;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        int opcao = -1;
        while (opcao != 0) {
            exibirOpcoes();
            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
                executarOpcao(opcao);
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida. Digite um número.");
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void exibirOpcoes() {
        System.out.println("\n SMARTBUSÃO - PERSISTÊNCIA POLIGLOTA (MongoDB + Riak KV) ");
        System.out.println("1. Cadastrar nova linha de ônibus");
        System.out.println("2. Atualizar paradas/horários de uma linha");
        System.out.println("3. Consultar horários por número da linha");
        System.out.println("4. Consultar horários por nome da linha");
        System.out.println("5. Registrar parada para auditoria (GPS do ônibus)");
        System.out.println("6. Auditar cumprimento de horários por linha e data");
        System.out.println("7. Atualizar telemetria em tempo real (GPS + passageiros)");
        System.out.println("8. Consultar localização e lotação atual de um ônibus");
        System.out.println("9. Consultar total de passageiros que entraram numa linha/dia");
        System.out.println("10. Popular dados de demonstração (Seed)");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void executarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarLinha();
            case 2 -> atualizarParadas();
            case 3 -> consultarPorNumero();
            case 4 -> consultarPorNome();
            case 5 -> registrarAuditoria();
            case 6 -> auditarHorarios();
            case 7 -> atualizarTelemetria();
            case 8 -> consultarTelemetria();
            case 9 -> consultarPassageirosDia();
            case 10 -> popularDadosDemo();
            case 0 -> System.out.println("Encerrando...");
            default -> System.out.println("Opção desconhecida.");
        }
    }

    private void cadastrarLinha() {
        System.out.print("Número da linha: ");
        String numero = scanner.nextLine().trim();
        System.out.print("Nome da linha: ");
        String nome = scanner.nextLine().trim();
        System.out.print("IDs dos ônibus separados por vírgula (ex: BUS-101,BUS-102): ");
        List<String> onibus = Arrays.stream(scanner.nextLine().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        List<ParadaProgramada> paradas = lerParadas();
        linhaService.cadastrarLinha(new LinhaOnibus(numero, nome, onibus, paradas));
        System.out.println("Linha cadastrada com sucesso no MongoDB.");
    }

    private void atualizarParadas() {
        System.out.print("Número da linha a atualizar: ");
        String numero = scanner.nextLine().trim();
        List<ParadaProgramada> paradas = lerParadas();
        linhaService.atualizarParadas(numero, paradas);
        System.out.println("Paradas atualizadas com sucesso.");
    }

    private List<ParadaProgramada> lerParadas() {
        List<ParadaProgramada> paradas = new ArrayList<>();
        System.out.print("Quantas paradas deseja informar? ");
        int qtd = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 1; i <= qtd; i++) {
            System.out.println("--- Parada " + i + " ---");
            System.out.print("Código da parada (ex: P01): ");
            String cod = scanner.nextLine().trim();
            System.out.print("Nome da parada: ");
            String nome = scanner.nextLine().trim();
            System.out.print("Latitude: ");
            double lat = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Longitude: ");
            double lon = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Horários previstos separados por vírgula (ex: 07:00,08:00,09:00): ");
            List<String> horarios = Arrays.stream(scanner.nextLine().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            paradas.add(new ParadaProgramada(cod, nome, new Coordenada(lat, lon), horarios));
        }
        return paradas;
    }

    private void consultarPorNumero() {
        System.out.print("Número da linha: ");
        String numero = scanner.nextLine().trim();
        Optional<LinhaOnibus> opt = linhaService.buscarPorNumero(numero);
        if (opt.isEmpty()) {
            System.out.println("Linha não encontrada.");
            return;
        }
        exibirLinha(opt.get());
    }

    private void consultarPorNome() {
        System.out.print("Trecho do nome da linha: ");
        String trecho = scanner.nextLine().trim();
        List<LinhaOnibus> linhas = linhaService.buscarPorNome(trecho);
        if (linhas.isEmpty()) {
            System.out.println("Nenhuma linha encontrada.");
            return;
        }
        for (LinhaOnibus l : linhas) {
            exibirLinha(l);
        }
    }

    private void exibirLinha(LinhaOnibus linha) {
        System.out.println("\nLinha " + linha.getNumeroLinha() + " - " + linha.getNomeLinha());
        System.out.println("Ônibus alocados: " + linha.getIdsOnibus());
        for (ParadaProgramada p : linha.getParadas()) {
            System.out.println("  * " + p.getCodigoParada() + " - " + p.getNomeParada()
                    + " " + p.getLocalizacao() + " | Horários: " + p.getHorariosPrevistos());
        }
    }

    private void registrarAuditoria() {
        System.out.print("Número da linha: ");
        String numero = scanner.nextLine().trim();
        System.out.print("ID do ônibus: ");
        String idOnibus = scanner.nextLine().trim();
        System.out.print("Código da parada: ");
        String codParada = scanner.nextLine().trim();
        System.out.print("Latitude detectada: ");
        double lat = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Longitude detectada: ");
        double lon = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Horário real (HH:mm, deixe vazio para agora): ");
        String horaStr = scanner.nextLine().trim();
        LocalDateTime dataHora = horaStr.isEmpty()
                ? LocalDateTime.now()
                : LocalDateTime.of(LocalDate.now(), LocalTime.parse(horaStr));

        auditoriaService.registrarParada(numero, idOnibus, codParada, new Coordenada(lat, lon), dataHora);
        System.out.println("Parada registrada para auditoria.");
    }

    private void auditarHorarios() {
        System.out.print("Número da linha: ");
        String numero = scanner.nextLine().trim();
        System.out.print("Data (AAAA-MM-DD, deixe vazio para hoje): ");
        String dataStr = scanner.nextLine().trim();
        LocalDate data = dataStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dataStr);

        List<String> relatorio = auditoriaService.gerarRelatorioCumprimento(numero, data);
        if (relatorio.isEmpty()) {
            System.out.println("Nenhum registro de auditoria encontrado para essa data.");
            return;
        }
        System.out.println("\n--- Relatório de Auditoria (" + numero + " em " + data + ") ---");
        relatorio.forEach(System.out::println);
    }

    private void atualizarTelemetria() {
        System.out.print("ID do ônibus: ");
        String idOnibus = scanner.nextLine().trim();
        System.out.print("Número da linha: ");
        String numero = scanner.nextLine().trim();
        System.out.print("Latitude atual: ");
        double lat = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Longitude atual: ");
        double lon = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Passageiros que entraram agora: ");
        int entradas = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Passageiros que saíram agora: ");
        int saidas = Integer.parseInt(scanner.nextLine().trim());

        TelemetriaOnibus t = telemetriaService.atualizarTelemetria(
                idOnibus, numero, new Coordenada(lat, lon), entradas, saidas
        );
        System.out.println("Telemetria salva no Riak KV. Passageiros no ônibus agora: " + t.getPassageirosNoMomento());
    }

    private void consultarTelemetria() {
        System.out.print("ID do ônibus: ");
        String idOnibus = scanner.nextLine().trim();
        Optional<TelemetriaOnibus> opt = telemetriaService.consultarTelemetria(idOnibus);
        if (opt.isEmpty()) {
            System.out.println("Sem dados de telemetria em tempo real para o ônibus " + idOnibus);
            return;
        }
        TelemetriaOnibus t = opt.get();
        System.out.println("\nÔnibus " + t.getIdOnibus() + " (Linha " + t.getNumeroLinha() + ")");
        System.out.println("Posição atual: " + t.getPosicaoAtual());
        System.out.println("Entraram hoje: " + t.getEntraramHoje() + " | Saíram hoje: " + t.getSairamHoje());
        System.out.println("Lotação atual: " + t.getPassageirosNoMomento() + " passageiros");
        System.out.println("Última atualização: " + t.getUltimaAtualizacao());
    }

    private void consultarPassageirosDia() {
        System.out.print("Número da linha: ");
        String numero = scanner.nextLine().trim();
        System.out.print("Data (AAAA-MM-DD, deixe vazio para hoje): ");
        String dataStr = scanner.nextLine().trim();
        LocalDate data = dataStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dataStr);

        Optional<PassageirosLinhaDia> opt = telemetriaService.consultarPassageirosLinhaDia(numero, data);
        long total = opt.map(PassageirosLinhaDia::getTotalEntradas).orElse(0L);
        System.out.println("Total de passageiros que entraram na linha " + numero + " em " + data + ": " + total);
    }

    private void popularDadosDemo() {
        List<ParadaProgramada> paradas510 = List.of(
                new ParadaProgramada("P01", "Terminal Santa Rita", new Coordenada(-7.1150, -34.9780), List.of("07:00", "08:00", "09:00")),
                new ParadaProgramada("P02", "Integração Centro", new Coordenada(-7.1195, -34.8820), List.of("07:35", "08:35", "09:35"))
        );
        linhaService.cadastrarLinha(new LinhaOnibus("510", "Santa Rita / Centro", List.of("BUS-510A", "BUS-510B"), paradas510));

        auditoriaService.registrarParada(
                "510", "BUS-510A", "P01",
                new Coordenada(-7.1151, -34.9781),
                LocalDateTime.of(LocalDate.now(), LocalTime.of(7, 4))
        );

        telemetriaService.atualizarTelemetria(
                "BUS-510A", "510",
                new Coordenada(-7.1170, -34.9300),
                28, 10
        );

        System.out.println("Dados de demonstração populados no MongoDB e no Riak KV (Linha 510, Ônibus BUS-510A).");
    }
}