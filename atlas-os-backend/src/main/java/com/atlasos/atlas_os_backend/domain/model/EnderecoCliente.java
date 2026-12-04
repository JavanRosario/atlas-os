package com.atlasos.atlas_os_backend.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnderecoCliente {

    @Column(name = "nm_cep", length = 8)
    private String cep;

    @Column(name = "nm_logradouro", length = 180)
    private String logradouro;

    @Column(name = "nm_numero", length = 20)
    private String numero;

    @Column(name = "nm_complemento", length = 100)
    private String complemento;

    @Column(name = "nm_bairro", length = 100)
    private String bairro;

    @Column(name = "nm_cidade", length = 100)
    private String cidade;

    @Column(name = "sg_uf", length = 2)
    private String uf;

    public boolean estaVazio() {
        return isBlank(cep) && isBlank(logradouro) && isBlank(numero)
                && isBlank(complemento) && isBlank(bairro) && isBlank(cidade) && isBlank(uf);
    }

    private static boolean isBlank(String valor) {
        return valor == null || valor.isBlank();
    }

    @Override
    public String toString() {
        return "EnderecoCliente[protegido]";
    }
}
