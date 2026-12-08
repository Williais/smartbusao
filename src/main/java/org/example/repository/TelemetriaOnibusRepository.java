package org.example.repository;

import org.example.model.TelemetriaOnibus;

import java.util.Optional;

public interface TelemetriaOnibusRepository {
    void salvar(TelemetriaOnibus telemetria);
    Optional<TelemetriaOnibus> buscarPorOnibus(String idOnibus);
}