package com.atlasos.atlas_os_backend.utils;

import com.atlasos.atlas_os_backend.domain.model.celular.Celular;

import java.time.LocalDate;

public final class CelularTestDataBuilder {

    private Long id;
    private String modelo;
    private String fabricante;
    private LocalDate dataLancamento;
    private Integer memoriaRam;
    private Integer armazenamento;
    private Integer tamanhoBateria;
    private Integer tamanhoTela;
    private String tecnologiaTela;
    private String tecnologiaCamera;
    private String conectorDeCarga;
    private String tensaoDeCarga;
    private String processador;
    private Integer totalCamerasTraseiras;
    private Integer totalMpCameraFrontal;
    private Boolean temCarregamentoSemFio;
    private Boolean tem5g;

    private CelularTestDataBuilder() {
    }

    public static CelularTestDataBuilder umCelularApple() {
        CelularTestDataBuilder builder = new CelularTestDataBuilder();
        builder.id = 1L;
        builder.modelo = "iPhone 15 Pro";
        builder.fabricante = "Apple";
        builder.dataLancamento = LocalDate.of(2023, 9, 22);
        builder.memoriaRam = 8;
        builder.armazenamento = 256;
        builder.tamanhoBateria = 3274;
        builder.tamanhoTela = 61;
        builder.tecnologiaTela = "Super Retina XDR OLED";
        builder.tecnologiaCamera = "Tripla 48MP + 12MP + 12MP";
        builder.conectorDeCarga = "USB-C";
        builder.tensaoDeCarga = "20W";
        builder.processador = "Apple A17 Pro";
        builder.totalCamerasTraseiras = 3;
        builder.totalMpCameraFrontal = 12;
        builder.temCarregamentoSemFio = Boolean.TRUE;
        builder.tem5g = Boolean.TRUE;
        return builder;
    }

    public static CelularTestDataBuilder umCelularSamsung() {
        CelularTestDataBuilder builder = new CelularTestDataBuilder();
        builder.id = 2L;
        builder.modelo = "Galaxy S24 Ultra";
        builder.fabricante = "Samsung";
        builder.dataLancamento = LocalDate.of(2024, 1, 17);
        builder.memoriaRam = 12;
        builder.armazenamento = 512;
        builder.tamanhoBateria = 5000;
        builder.tamanhoTela = 68;
        builder.tecnologiaTela = "Dynamic AMOLED 2X";
        builder.tecnologiaCamera = "Quádrupla 200MP + 50MP + 12MP + 10MP";
        builder.conectorDeCarga = "USB-C";
        builder.tensaoDeCarga = "45W";
        builder.processador = "Snapdragon 8 Gen 3";
        builder.totalCamerasTraseiras = 4;
        builder.totalMpCameraFrontal = 12;
        builder.temCarregamentoSemFio = Boolean.TRUE;
        builder.tem5g = Boolean.TRUE;
        return builder;
    }

    public CelularTestDataBuilder comId(Long id) {
        this.id = id;
        return this;
    }

    public CelularTestDataBuilder comModelo(String modelo) {
        this.modelo = modelo;
        return this;
    }

    public CelularTestDataBuilder comFabricante(String fabricante) {
        this.fabricante = fabricante;
        return this;
    }

    public CelularTestDataBuilder comDataLancamento(LocalDate dataLancamento) {
        this.dataLancamento = dataLancamento;
        return this;
    }

    public CelularTestDataBuilder comMemoriaRam(Integer memoriaRam) {
        this.memoriaRam = memoriaRam;
        return this;
    }

    public CelularTestDataBuilder comArmazenamento(Integer armazenamento) {
        this.armazenamento = armazenamento;
        return this;
    }

    public CelularTestDataBuilder comTamanhoBateria(Integer tamanhoBateria) {
        this.tamanhoBateria = tamanhoBateria;
        return this;
    }

    public CelularTestDataBuilder comTamanhoTela(Integer tamanhoTela) {
        this.tamanhoTela = tamanhoTela;
        return this;
    }

    public CelularTestDataBuilder comTecnologiaTela(String tecnologiaTela) {
        this.tecnologiaTela = tecnologiaTela;
        return this;
    }

    public CelularTestDataBuilder comTecnologiaCamera(String tecnologiaCamera) {
        this.tecnologiaCamera = tecnologiaCamera;
        return this;
    }

    public CelularTestDataBuilder comConectorDeCarga(String conectorDeCarga) {
        this.conectorDeCarga = conectorDeCarga;
        return this;
    }

    public CelularTestDataBuilder comTensaoDeCarga(String tensaoDeCarga) {
        this.tensaoDeCarga = tensaoDeCarga;
        return this;
    }

    public CelularTestDataBuilder comProcessador(String processador) {
        this.processador = processador;
        return this;
    }

    public CelularTestDataBuilder comTotalCamerasTraseiras(Integer totalCamerasTraseiras) {
        this.totalCamerasTraseiras = totalCamerasTraseiras;
        return this;
    }

    public CelularTestDataBuilder comTotalMpCameraFrontal(Integer totalMpCameraFrontal) {
        this.totalMpCameraFrontal = totalMpCameraFrontal;
        return this;
    }

    public CelularTestDataBuilder comCarregamentoSemFio(Boolean temCarregamentoSemFio) {
        this.temCarregamentoSemFio = temCarregamentoSemFio;
        return this;
    }

    public CelularTestDataBuilder com5g(Boolean tem5g) {
        this.tem5g = tem5g;
        return this;
    }

    public Celular construir() {
        Celular celular = new Celular();
        celular.setId(this.id);
        celular.setModelo(this.modelo);
        celular.setFabricante(this.fabricante);
        celular.setDataLancamento(this.dataLancamento);
        celular.setMemoriaRam(this.memoriaRam);
        celular.setArmazenamento(this.armazenamento);
        celular.setTamanhoBateria(this.tamanhoBateria);
        celular.setTamanhoTela(this.tamanhoTela);
        celular.setTecnologiaTela(this.tecnologiaTela);
        celular.setTecnologiaCamera(this.tecnologiaCamera);
        celular.setConectorDeCarga(this.conectorDeCarga);
        celular.setTensaoDeCarga(this.tensaoDeCarga);
        celular.setProcessador(this.processador);
        celular.setTotalCamerasTraseiras(this.totalCamerasTraseiras);
        celular.setTotalMpCameraFrontal(this.totalMpCameraFrontal);
        celular.setTemCarregamentoSemFio(this.temCarregamentoSemFio);
        celular.setTem5g(this.tem5g);
        return celular;
    }
}
