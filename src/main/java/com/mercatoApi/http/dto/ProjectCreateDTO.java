package com.mercatoApi.http.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;

public class ProjectCreateDTO {
    private String nomeProjeto;
    private String nomeUser;
    private ArrayList<Integer> itensSelec;
    private String empresa;
    @JsonAlias({"nomeDaSala"})
    private List<ProjectRoomDTO> salas = new ArrayList<>();

    // Getters e Setters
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

    public ArrayList<Integer> getItensSelec() {
        return itensSelec;
    }

    public void setItensSelec(ArrayList<Integer> itensSelec) {
        this.itensSelec = itensSelec;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public List<ProjectRoomDTO> getSalas() {
        return salas;
    }

    public void setSalas(List<ProjectRoomDTO> salas) {
        this.salas = salas;
    }

    /**
     * Compatibilidade com o payload antigo que enviava "nomeDaSala".
     */
    @Deprecated
    public List<ProjectRoomDTO> getNomeDaSala() {
        return salas;
    }

    /**
     * Compatibilidade com o payload antigo que enviava "nomeDaSala".
     */
    @Deprecated
    public void setNomeDaSala(List<ProjectRoomDTO> nomeDaSala) {
        this.salas = nomeDaSala;
    }
}
