package org.example.model;

import java.time.LocalDateTime;

public class RegistroAuditoriaParada {

    private String id;
    private String numeroLinha;
    private String idOnibus;
    private String codigoParada;
    private Coordenada localizacaoDetectada;
    private LocalDateTime dataHoraReal;

    public RegistroAuditoriaParada() {
    }

    public RegistroAuditoriaParada(String id, String numeroLinha, String idOnibus, String codigoParada,
                                   Coordenada localizacaoDetectada, LocalDateTime dataHoraReal) {
        this.id = id;
        this.numeroLinha = numeroLinha;
        this.idOnibus = idOnibus;
        this.codigoParada = codigoParada;
        this.localizacaoDetectada = localizacaoDetectada;
        this.dataHoraReal = dataHoraReal;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNumeroLinha() {
        return numeroLinha;
    }

    public void setNumeroLinha(String numeroLinha) {
        this.numeroLinha = numeroLinha;
    }

    public String getIdOnibus() {
        return idOnibus;
    }

    public void setIdOnibus(String idOnibus) {
        this.idOnibus = idOnibus;
    }

    public String getCodigoParada() {
        return codigoParada;
    }

    public void setCodigoParada(String codigoParada) {
        this.codigoParada = codigoParada;
    }

    public Coordenada getLocalizacaoDetectada() {
        return localizacaoDetectada;
    }

    public void setLocalizacaoDetectada(Coordenada localizacaoDetectada) {
        this.localizacaoDetectada = localizacaoDetectada;
    }

    public LocalDateTime getDataHoraReal() {
        return dataHoraReal;
    }

    public void setDataHoraReal(LocalDateTime dataHoraReal) {
        this.dataHoraReal = dataHoraReal;
    }
}