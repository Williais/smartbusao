package org.example.model;

import java.time.LocalDate;

public class PassageirosLinhaDia {

    private String numeroLinha;
    private LocalDate data;
    private long totalEntradas;

    public PassageirosLinhaDia() {
    }

    public PassageirosLinhaDia(String numeroLinha, LocalDate data, long totalEntradas) {
        this.numeroLinha = numeroLinha;
        this.data = data;
        this.totalEntradas = totalEntradas;
    }

    public String getNumeroLinha() {
        return numeroLinha;
    }

    public void setNumeroLinha(String numeroLinha) {
        this.numeroLinha = numeroLinha;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public long getTotalEntradas() {
        return totalEntradas;
    }

    public void setTotalEntradas(long totalEntradas) {
        this.totalEntradas = totalEntradas;
    }
}