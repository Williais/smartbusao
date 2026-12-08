package org.example.model;

import java.time.Instant;
import java.time.LocalDate;

public class TelemetriaOnibus {

    private String idOnibus;
    private String numeroLinha;
    private Coordenada posicaoAtual;
    private int entraramHoje;
    private int sairamHoje;
    private LocalDate dataReferencia;
    private Instant ultimaAtualizacao;

    public TelemetriaOnibus() {
    }

    public TelemetriaOnibus(String idOnibus, String numeroLinha, Coordenada posicaoAtual,
                            int entraramHoje, int sairamHoje, LocalDate dataReferencia, Instant ultimaAtualizacao) {
        this.idOnibus = idOnibus;
        this.numeroLinha = numeroLinha;
        this.posicaoAtual = posicaoAtual;
        this.entraramHoje = entraramHoje;
        this.sairamHoje = sairamHoje;
        this.dataReferencia = dataReferencia;
        this.ultimaAtualizacao = ultimaAtualizacao;
    }

    public int getPassageirosNoMomento() {
        return Math.max(0, entraramHoje - sairamHoje);
    }

    public String getIdOnibus() {
        return idOnibus;
    }

    public void setIdOnibus(String idOnibus) {
        this.idOnibus = idOnibus;
    }

    public String getNumeroLinha() {
        return numeroLinha;
    }

    public void setNumeroLinha(String numeroLinha) {
        this.numeroLinha = numeroLinha;
    }

    public Coordenada getPosicaoAtual() {
        return posicaoAtual;
    }

    public void setPosicaoAtual(Coordenada posicaoAtual) {
        this.posicaoAtual = posicaoAtual;
    }

    public int getEntraramHoje() {
        return entraramHoje;
    }

    public void setEntraramHoje(int entraramHoje) {
        this.entraramHoje = entraramHoje;
    }

    public int getSairamHoje() {
        return sairamHoje;
    }

    public void setSairamHoje(int sairamHoje) {
        this.sairamHoje = sairamHoje;
    }

    public LocalDate getDataReferencia() {
        return dataReferencia;
    }

    public void setDataReferencia(LocalDate dataReferencia) {
        this.dataReferencia = dataReferencia;
    }

    public Instant getUltimaAtualizacao() {
        return ultimaAtualizacao;
    }

    public void setUltimaAtualizacao(Instant ultimaAtualizacao) {
        this.ultimaAtualizacao = ultimaAtualizacao;
    }
}