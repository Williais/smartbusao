package org.example.repository;

import org.example.model.RegistroAuditoriaParada;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditoriaParadaRepository {
    void registrarParada(RegistroAuditoriaParada registro);
    List<RegistroAuditoriaParada> buscarPorLinhaEPeriodo(String numeroLinha, LocalDateTime inicio, LocalDateTime fim);
}