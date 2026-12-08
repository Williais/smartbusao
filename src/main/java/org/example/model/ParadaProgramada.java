package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class ParadaProgramada {

    private String codigoParada;
    private String nomeParada;
    private Coordenada localizacao;
    private List<String> horariosPrevistos = new ArrayList<>();

    public ParadaProgramada() {
    }

    public ParadaProgramada(String codigoParada, String nomeParada, Coordenada localizacao, List<String> horariosPrevistos) {
        this.codigoParada = codigoParada;
        this.nomeParada = nomeParada;
        this.localizacao = localizacao;
        this.horariosPrevistos = horariosPrevistos != null ? horariosPrevistos : new ArrayList<>();
    }

    public String getCodigoParada() {
        return codigoParada;
    }

    public void setCodigoParada(String codigoParada) {
        this.codigoParada = codigoParada;
    }

    public String getNomeParada() {
        return nomeParada;
    }

    public void setNomeParada(String nomeParada) {
        this.nomeParada = nomeParada;
    }

    public Coordenada getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(Coordenada localizacao) {
        this.localizacao = localizacao;
    }

    public List<String> getHorariosPrevistos() {
        return horariosPrevistos;
    }

    public void setHorariosPrevistos(List<String> horariosPrevistos) {
        this.horariosPrevistos = horariosPrevistos;
    }
}