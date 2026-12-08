package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class LinhaOnibus {

    private String numeroLinha;
    private String nomeLinha;
    private List<String> idsOnibus = new ArrayList<>();
    private List<ParadaProgramada> paradas = new ArrayList<>();

    public LinhaOnibus() {
    }

    public LinhaOnibus(String numeroLinha, String nomeLinha, List<String> idsOnibus, List<ParadaProgramada> paradas) {
        this.numeroLinha = numeroLinha;
        this.nomeLinha = nomeLinha;
        this.idsOnibus = idsOnibus != null ? idsOnibus : new ArrayList<>();
        this.paradas = paradas != null ? paradas : new ArrayList<>();
    }

    public String getNumeroLinha() {
        return numeroLinha;
    }

    public void setNumeroLinha(String numeroLinha) {
        this.numeroLinha = numeroLinha;
    }

    public String getNomeLinha() {
        return nomeLinha;
    }

    public void setNomeLinha(String nomeLinha) {
        this.nomeLinha = nomeLinha;
    }

    public List<String> getIdsOnibus() {
        return idsOnibus;
    }

    public void setIdsOnibus(List<String> idsOnibus) {
        this.idsOnibus = idsOnibus;
    }

    public List<ParadaProgramada> getParadas() {
        return paradas;
    }

    public void setParadas(List<ParadaProgramada> paradas) {
        this.paradas = paradas;
    }
}