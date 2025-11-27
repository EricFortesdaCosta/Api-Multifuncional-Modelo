package com.mercatoApi.http.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um agrupamento de itens por sala dentro de um projeto.
 */
public class ProjectRoomDTO {
    private String nomeDaSala;
    private List<Integer> itens = new ArrayList<>();

    public ProjectRoomDTO() {
        // default constructor required for serializers
    }

    public ProjectRoomDTO(String nomeDaSala, List<Integer> itens) {
        this.nomeDaSala = nomeDaSala;
        if (itens != null) {
            this.itens = itens;
        }
    }

    public String getNomeDaSala() {
        return nomeDaSala;
    }

    public void setNomeDaSala(String nomeDaSala) {
        this.nomeDaSala = nomeDaSala;
    }

    public List<Integer> getItens() {
        return itens;
    }

    public void setItens(List<Integer> itens) {
        this.itens = itens != null ? itens : new ArrayList<>();
    }
}
