package org.example.repository;

import org.example.model.LinhaOnibus;

import java.util.List;
import java.util.Optional;

public interface LinhaOnibusRepository {
    void salvar(LinhaOnibus linha);
    void atualizar(LinhaOnibus linha);
    Optional<LinhaOnibus> buscarPorNumero(String numeroLinha);
    List<LinhaOnibus> buscarPorNome(String trechoNome);
}