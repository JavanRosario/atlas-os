package com.atlasos.atlas_os_backend.api.v1.model;

public record AparelhoResumoModel(
        Long id,
        Long clienteId,
        String nomeCliente,
        Long celularId,
        String marca,
        String modelo,
        String imei,
        String numeroSerie,
        String cor,
        String observacoes
) {
    @Override
    public String toString() {
        return "AparelhoResumoModel[id=" + id + ", clienteId=" + clienteId + "]";
    }
}
