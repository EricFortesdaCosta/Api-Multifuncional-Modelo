package com.mercatoApi.http.dto.sub;

/**
 * Representa um item individual dentro da lista 'comunicacao' de um produto.
 */
public class ComunicacaoItemDTO {
    // Estes são exemplos de campos. Adapte para os nomes exatos que você tem no seu Firestore.
    private String tipo;
    private String protocolo;

    // Construtor vazio é essencial para o Firestore
    public ComunicacaoItemDTO() {}

    // Getters e Setters
    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
    }
}