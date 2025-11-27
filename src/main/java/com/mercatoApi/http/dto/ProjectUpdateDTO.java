package com.mercatoApi.http.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;

public class ProjectUpdateDTO {
    private String nomeProjeto;
    private String nomeUser;
    private String empresa;
    private List<Integer> itensSelec;
    @JsonAlias({"nomeDaSala"})
    private List<ProjectRoomDTO> salas;

    public String getNomeProjeto() {
        return nomeProjeto;
    }

    public void setNomeProjeto(String nomeProjeto) {
        this.nomeProjeto = nomeProjeto;
    }

    public String getNomeUser() {
        return nomeUser;
    }

    public void setNomeUser(String nomeUser) {
        this.nomeUser = nomeUser;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public List<Integer> getItensSelec() {
        return itensSelec;
    }

    public void setItensSelec(List<Integer> itensSelec) {
        this.itensSelec = itensSelec;
    }

    public List<ProjectRoomDTO> getSalas() {
        return salas;
    }

    public void setSalas(List<ProjectRoomDTO> salas) {
        this.salas = salas;
    }

    @Deprecated
    public List<ProjectRoomDTO> getNomeDaSala() {
        return salas;
    }

    @Deprecated
    public void setNomeDaSala(List<ProjectRoomDTO> nomeDaSala) {
        this.salas = nomeDaSala;
    }

    public boolean hasUpdates() {
        return nomeProjeto != null || nomeUser != null || empresa != null || itensSelec != null || salas != null;
    }
}
