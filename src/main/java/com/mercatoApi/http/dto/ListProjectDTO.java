package com.mercatoApi.http.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ListProjectDTO {
    private String id;
    private String userId;
    private String nomeProjeto;
    private String nomeUser = "Default";
    private String empresa = "mercato";
    private Instant createdAt;
    private List<ProjectRoomDTO> salas = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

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
        this.nomeUser = nomeUser != null && !nomeUser.isBlank() ? nomeUser : "Default";
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa != null && !empresa.isBlank() ? empresa : "mercato";
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<ProjectRoomDTO> getSalas() {
        return salas;
    }

    public void setSalas(List<ProjectRoomDTO> salas) {
        this.salas = salas != null ? salas : new ArrayList<>();
    }

    /**
     * Mantem compatibilidade com o nome antigo do campo.
     */
    @Deprecated
    public List<ProjectRoomDTO> getNomeDaSala() {
        return salas;
    }

    /**
     * Mantem compatibilidade com o nome antigo do campo.
     */
    @Deprecated
    public void setNomeDaSala(List<ProjectRoomDTO> nomeDaSala) {
        setSalas(nomeDaSala);
    }
}
