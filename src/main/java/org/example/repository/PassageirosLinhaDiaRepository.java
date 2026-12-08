package org.example.repository;

import org.example.model.PassageirosLinhaDia;

import java.time.LocalDate;
import java.util.Optional;

public interface PassageirosLinhaDiaRepository {
    void incrementarEntradas(String numeroLinha, LocalDate data, int quantidade);
    Optional<PassageirosLinhaDia> buscarTotalPorLinhaEData(String numeroLinha, LocalDate data);
}