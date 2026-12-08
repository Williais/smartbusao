package org.example.service;

import org.example.model.LinhaOnibus;
import org.example.model.ParadaProgramada;
import org.example.repository.LinhaOnibusRepository;

import java.util.List;
import java.util.Optional;

public class LinhaOnibusService {

    private final LinhaOnibusRepository linhaRepository;

    public LinhaOnibusService(LinhaOnibusRepository linhaRepository) {
        this.linhaRepository = linhaRepository;
    }

    public void cadastrarLinha(LinhaOnibus linha) {
        linhaRepository.salvar(linha);
    }

    public void atualizarParadas(String numeroLinha, List<ParadaProgramada> novasParadas) {
        LinhaOnibus linha = linhaRepository.buscarPorNumero(numeroLinha)
                .orElseThrow(() -> new IllegalArgumentException("Linha não encontrada: " + numeroLinha));
        linha.setParadas(novasParadas);
        linhaRepository.atualizar(linha);
    }

    public Optional<LinhaOnibus> buscarPorNumero(String numeroLinha) {
        return linhaRepository.buscarPorNumero(numeroLinha);
    }

    public List<LinhaOnibus> buscarPorNome(String trechoNome) {
        return linhaRepository.buscarPorNome(trechoNome);
    }
}