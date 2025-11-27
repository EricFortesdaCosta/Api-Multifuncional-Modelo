package com.mercatoApi.http.dto;

import com.mercatoApi.http.dto.sub.ComunicacaoItemDTO;

import java.util.List;

public class ProdutoDetailDTO{
    private int productId;
    private String fabricante;
    private String linha;
    private String familia;
    private String subfamilia;
    private String modelo;
    private String nome;
    private int io_di;
    private int io_do;
    private int io_ai;
    private int io_ao;
    private int io_ui;
    private boolean displayIntegrado;
    private boolean displayRemoto;
    private boolean expansaoSuporta;
    private String licenca_tipo;
    private int licencaLimiteDispositivos;
    private String licencaLimitePontos;
    private String observacoes;
    private List<String> protocolos;
    private List<ComunicacaoItemDTO> comunicacao;
    private List<String> io_analogs;
    private List<String> io_termistores;
    private List<String> alimentacao;
    private List<String> montagem;
    private List<String> recursos;
    private List<String> expansao_modulos;
    private List<String> sensorGrandezas;
    private List<String> sensorSinalSaida;

    // Construtor vazio é essencial para o Firestore
    public ProdutoDetailDTO() {}

    // Construtor completo para facilitar a criação
    public ProdutoDetailDTO(int productId, String fabricante, String linha, String familia, String subfamilia, String modelo, String nome, int io_di, int io_do, int io_ai, int io_ao, int io_ui, boolean displayIntegrado, boolean displayRemoto, boolean expansaoSuporta, String licenca_tipo, int licencaLimiteDispositivos, String licencaLimitePontos, String observacoes, List<String> protocolos, List<ComunicacaoItemDTO> comunicacao, List<String> io_analogs, List<String> io_termistores, List<String> alimentacao, List<String> montagem, List<String> recursos, List<String> expansao_modulos, List<String> sensorGrandezas, List<String> sensorSinalSaida) {
        this.productId = productId;
        this.fabricante = fabricante;
        this.linha = linha;
        this.familia = familia;
        this.subfamilia = subfamilia;
        this.modelo = modelo;
        this.nome = nome;
        this.io_di = io_di;
        this.io_do = io_do;
        this.io_ai = io_ai;
        this.io_ao = io_ao;
        this.io_ui = io_ui;
        this.displayIntegrado = displayIntegrado;
        this.displayRemoto = displayRemoto;
        this.expansaoSuporta = expansaoSuporta;
        this.licenca_tipo = licenca_tipo;
        this.licencaLimiteDispositivos = licencaLimiteDispositivos;
        this.licencaLimitePontos = licencaLimitePontos;
        this.observacoes = observacoes;
        this.protocolos = protocolos;
        this.comunicacao = comunicacao;
        this.io_analogs = io_analogs;
        this.io_termistores = io_termistores;
        this.alimentacao = alimentacao;
        this.montagem = montagem;
        this.recursos = recursos;
        this.expansao_modulos = expansao_modulos;
        this.sensorGrandezas = sensorGrandezas;
        this.sensorSinalSaida = sensorSinalSaida;
    }

    // Getters e Setters para todos os campos

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getFabricante() { return fabricante; }
    public void setFabricante(String fabricante) { this.fabricante = fabricante; }

    public String getLinha() { return linha; }
    public void setLinha(String linha) { this.linha = linha; }

    public String getFamilia() { return familia; }
    public void setFamilia(String familia) { this.familia = familia; }

    public String getSubfamilia() { return subfamilia; }
    public void setSubfamilia(String subfamilia) { this.subfamilia = subfamilia; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getIo_di() { return io_di; }
    public void setIo_di(int io_di) { this.io_di = io_di; }

    public int getIo_do() { return io_do; }
    public void setIo_do(int io_do) { this.io_do = io_do; }

    public int getIo_ai() { return io_ai; }
    public void setIo_ai(int io_ai) { this.io_ai = io_ai; }

    public int getIo_ao() { return io_ao; }
    public void setIo_ao(int io_ao) { this.io_ao = io_ao; }

    public int getIo_ui() { return io_ui; }
    public void setIo_ui(int io_ui) { this.io_ui = io_ui; }

    public boolean isDisplayIntegrado() { return displayIntegrado; }
    public void setDisplayIntegrado(boolean displayIntegrado) { this.displayIntegrado = displayIntegrado; }

    public boolean isDisplayRemoto() { return displayRemoto; }
    public void setDisplayRemoto(boolean displayRemoto) { this.displayRemoto = displayRemoto; }

    public boolean isExpansaoSuporta() { return expansaoSuporta; }
    public void setExpansaoSuporta(boolean expansaoSuporta) { this.expansaoSuporta = expansaoSuporta; }

    public String getLicenca_tipo() { return licenca_tipo; }
    public void setLicenca_tipo(String licenca_tipo) { this.licenca_tipo = licenca_tipo; }

    public int getLicencaLimiteDispositivos() { return licencaLimiteDispositivos; }
    public void setLicencaLimiteDispositivos(int licencaLimiteDispositivos) { this.licencaLimiteDispositivos = licencaLimiteDispositivos; }

    public String getLicencaLimitePontos() { return licencaLimitePontos; }
    public void setLicencaLimitePontos(String licencaLimitePontos) { this.licencaLimitePontos = licencaLimitePontos; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public List<String> getProtocolos() { return protocolos; }
    public void setProtocolos(List<String> protocolos) { this.protocolos = protocolos; }

    public List<ComunicacaoItemDTO> getComunicacao() { return comunicacao; }
    public void setComunicacao(List<ComunicacaoItemDTO> comunicacao) { this.comunicacao = comunicacao; }

    public List<String> getIo_analogs() { return io_analogs; }
    public void setIo_analogs(List<String> io_analogs) { this.io_analogs = io_analogs; }

    public List<String> getIo_termistores() { return io_termistores; }
    public void setIo_termistores(List<String> io_termistores) { this.io_termistores = io_termistores; }

    public List<String> getAlimentacao() { return alimentacao; }
    public void setAlimentacao(List<String> alimentacao) { this.alimentacao = alimentacao; }

    public List<String> getMontagem() { return montagem; }
    public void setMontagem(List<String> montagem) { this.montagem = montagem; }

    public List<String> getRecursos() { return recursos; }
    public void setRecursos(List<String> recursos) { this.recursos = recursos; }

    public List<String> getExpansao_modulos() { return expansao_modulos; }
    public void setExpansao_modulos(List<String> expansao_modulos) { this.expansao_modulos = expansao_modulos; }

    public List<String> getSensorGrandezas() { return sensorGrandezas; }
    public void setSensorGrandezas(List<String> sensorGrandezas) { this.sensorGrandezas = sensorGrandezas; }

    public List<String> getSensorSinalSaida() { return sensorSinalSaida; }
    public void setSensorSinalSaida(List<String> sensorSinalSaida) { this.sensorSinalSaida = sensorSinalSaida; }
}
