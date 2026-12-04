package com.atlasos.atlas_os_backend.utils;

import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.model.EnderecoCliente;

public final class ClienteTestDataBuilder {

    private Long id;
    private Empresa empresa;
    private String nome;
    private String cpfCnpj;
    private String telefone;
    private String email;
    private String observacoes;
    private EnderecoCliente endereco;
    private Integer avaliacaoGeral;
    private String observacaoAvaliacao;

    private ClienteTestDataBuilder() {
    }

    public static ClienteTestDataBuilder umClientePadrao() {
        ClienteTestDataBuilder builder = new ClienteTestDataBuilder();
        builder.id = 1L;
        builder.empresa = criarEmpresa(10L);
        builder.nome = "Maria Silva";
        builder.cpfCnpj = "12345678901";
        builder.telefone = "(11) 98888-1111";
        builder.email = "maria@cliente.com";
        builder.observacoes = "Prefere contato via WhatsApp";
        builder.endereco = null;
        return builder;
    }

    public static ClienteTestDataBuilder umClienteComEndereco() {
        return umClientePadrao().comEndereco(umEnderecoNormalizado());
    }

    public static EnderecoCliente umEnderecoBruto() {
        return new EnderecoCliente(
                "01310-100",
                "  Avenida Paulista  ",
                " 1578 ",
                " Sala 42 ",
                " Bela Vista ",
                " São Paulo ",
                " sp "
        );
    }

    public static EnderecoCliente umEnderecoNormalizado() {
        return new EnderecoCliente(
                "01310100",
                "Avenida Paulista",
                "1578",
                "Sala 42",
                "Bela Vista",
                "São Paulo",
                "SP"
        );
    }

    public static EnderecoCliente umEnderecoEmBranco() {
        return new EnderecoCliente("   ", "", "  ", null, " ", "", "  ");
    }

    public ClienteTestDataBuilder comId(Long id) {
        this.id = id;
        return this;
    }

    public ClienteTestDataBuilder comEmpresa(Empresa empresa) {
        this.empresa = empresa;
        return this;
    }

    public ClienteTestDataBuilder comEmpresaId(Long empresaId) {
        this.empresa = criarEmpresa(empresaId);
        return this;
    }

    public ClienteTestDataBuilder comNome(String nome) {
        this.nome = nome;
        return this;
    }

    public ClienteTestDataBuilder comCpfCnpj(String cpfCnpj) {
        this.cpfCnpj = cpfCnpj;
        return this;
    }

    public ClienteTestDataBuilder comTelefone(String telefone) {
        this.telefone = telefone;
        return this;
    }

    public ClienteTestDataBuilder comEmail(String email) {
        this.email = email;
        return this;
    }

    public ClienteTestDataBuilder comObservacoes(String observacoes) {
        this.observacoes = observacoes;
        return this;
    }

    public ClienteTestDataBuilder comEndereco(EnderecoCliente endereco) {
        this.endereco = endereco;
        return this;
    }

    public ClienteTestDataBuilder comAvaliacaoGeral(Integer avaliacaoGeral) {
        this.avaliacaoGeral = avaliacaoGeral;
        return this;
    }

    public ClienteTestDataBuilder comObservacaoAvaliacao(String observacaoAvaliacao) {
        this.observacaoAvaliacao = observacaoAvaliacao;
        return this;
    }

    public Cliente construir() {
        Cliente cliente = new Cliente();
        cliente.setId(this.id);
        cliente.setEmpresa(this.empresa);
        cliente.setNome(this.nome);
        cliente.setCpfCnpj(this.cpfCnpj);
        cliente.setTelefone(this.telefone);
        cliente.setEmail(this.email);
        cliente.setObservacoes(this.observacoes);
        cliente.setEndereco(this.endereco);
        cliente.setAvaliacaoGeral(this.avaliacaoGeral);
        cliente.setObservacaoAvaliacao(this.observacaoAvaliacao);
        return cliente;
    }

    private static Empresa criarEmpresa(Long empresaId) {
        Empresa empresa = new Empresa();
        empresa.setId(empresaId);
        empresa.setNomeFantasia("Empresa " + empresaId);
        return empresa;
    }
}
