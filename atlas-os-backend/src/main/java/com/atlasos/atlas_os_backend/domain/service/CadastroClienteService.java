package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.exception.EmpresaNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.model.EnderecoCliente;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CadastroClienteService {

    private final ClienteRepository clienteRepository;
    private final EmpresaRepository empresaRepository;
    private final SecurityChecks securityChecks;

    @Transactional(readOnly = true)
    public Page<Cliente> listar(String termo, Pageable pageable) {
        Long empresaId = exigirEmpresa();
        if (termo == null || termo.isBlank()) {
            return clienteRepository.findAllByEmpresaId(empresaId, pageable);
        }
        return clienteRepository.buscarPorEmpresaETermo(empresaId, termo.strip(), pageable);
    }

    @Transactional(readOnly = true)
    public Cliente buscarOuFalhar(Long clienteId) {
        Long empresaId = exigirEmpresa();
        return clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));
    }

    @Transactional
    public Cliente cadastrar(String nome, String cpfCnpjBruto, String telefone, String email, String observacoes) {
        return cadastrar(nome, cpfCnpjBruto, telefone, email, observacoes, null);
    }

    @Transactional
    public Cliente cadastrar(
            String nome,
            String cpfCnpjBruto,
            String telefone,
            String email,
            String observacoes,
            EnderecoCliente enderecoBruto
    ) {
        Long empresaId = exigirEmpresa();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new EmpresaNaoEncontradaException(empresaId));

        String cpfCnpj = normalizarCpfCnpj(cpfCnpjBruto);
        validarDuplicidadeCpfCnpj(empresaId, cpfCnpj, null);

        Cliente cliente = new Cliente();
        cliente.setEmpresa(empresa);
        cliente.setNome(nome.strip());
        cliente.setCpfCnpj(cpfCnpj);
        cliente.setTelefone(telefone.strip());
        cliente.setEmail(normalizarEmailOpcional(email));
        cliente.setObservacoes(normalizarTextoOpcional(observacoes));
        cliente.setEndereco(normalizarEndereco(enderecoBruto));

        Cliente salvo = clienteRepository.save(cliente);
        log.info("Cliente cadastrado: clienteId={} empresaId={}", salvo.getId(), empresaId);
        return salvo;
    }

    @Transactional
    public Cliente atualizar(Long clienteId, String nome, String cpfCnpjBruto, String telefone, String email, String observacoes) {
        return atualizar(clienteId, nome, cpfCnpjBruto, telefone, email, observacoes, null);
    }

    @Transactional
    public Cliente atualizar(
            Long clienteId,
            String nome,
            String cpfCnpjBruto,
            String telefone,
            String email,
            String observacoes,
            EnderecoCliente enderecoBruto
    ) {
        Long empresaId = exigirEmpresa();
        Cliente cliente = buscarOuFalhar(clienteId);

        String cpfCnpj = normalizarCpfCnpj(cpfCnpjBruto);
        validarDuplicidadeCpfCnpj(empresaId, cpfCnpj, cliente.getId());

        cliente.setNome(nome.strip());
        cliente.setCpfCnpj(cpfCnpj);
        cliente.setTelefone(telefone.strip());
        cliente.setEmail(normalizarEmailOpcional(email));
        cliente.setObservacoes(normalizarTextoOpcional(observacoes));
        cliente.setEndereco(normalizarEndereco(enderecoBruto));

        Cliente atualizado = clienteRepository.save(cliente);
        log.info("Cliente atualizado: clienteId={} empresaId={}", atualizado.getId(), empresaId);
        return atualizado;
    }

    @Transactional
    public Cliente atualizarAvaliacao(Long clienteId, Integer avaliacaoGeral, String observacaoAvaliacao) {
        Long empresaId = exigirEmpresa();
        if (avaliacaoGeral != null && (avaliacaoGeral < 1 || avaliacaoGeral > 5)) {
            throw new NegocioException("A avaliação geral do cliente deve estar entre 1 e 5 estrelas.");
        }
        Cliente cliente = buscarOuFalhar(clienteId);
        cliente.setAvaliacaoGeral(avaliacaoGeral);
        cliente.setObservacaoAvaliacao(normalizarTextoOpcional(observacaoAvaliacao));

        Cliente atualizado = clienteRepository.save(cliente);
        log.info("Avaliação interna de cliente atualizada: clienteId={} empresaId={} estrelas={}",
                atualizado.getId(), empresaId, avaliacaoGeral);
        return atualizado;
    }

    private EnderecoCliente normalizarEndereco(EnderecoCliente endereco) {
        if (endereco == null || endereco.estaVazio()) {
            return null;
        }
        String cepNormalizado = normalizarCepOpcional(endereco.getCep());
        String ufNormalizada = normalizarUfOpcional(endereco.getUf());
        return new EnderecoCliente(
                cepNormalizado,
                normalizarTextoOpcional(endereco.getLogradouro()),
                normalizarTextoOpcional(endereco.getNumero()),
                normalizarTextoOpcional(endereco.getComplemento()),
                normalizarTextoOpcional(endereco.getBairro()),
                normalizarTextoOpcional(endereco.getCidade()),
                ufNormalizada
        );
    }

    private String normalizarCepOpcional(String cep) {
        if (cep == null || cep.isBlank()) {
            return null;
        }
        String digitos = cep.replaceAll("\\D", "");
        if (digitos.length() != 8) {
            throw new NegocioException("CEP deve conter exatamente 8 dígitos numéricos.");
        }
        return digitos;
    }

    private String normalizarUfOpcional(String uf) {
        if (uf == null || uf.isBlank()) {
            return null;
        }
        String limpo = uf.strip().toUpperCase(Locale.ROOT);
        if (!limpo.matches("^[A-Z]{2}$")) {
            throw new NegocioException("UF deve conter exatamente 2 letras.");
        }
        return limpo;
    }

    private String normalizarTextoOpcional(String valor) {
        return valor != null && !valor.isBlank() ? valor.strip() : null;
    }

    private void validarDuplicidadeCpfCnpj(Long empresaId, String cpfCnpj, Long clienteIdAtual) {
        if (cpfCnpj == null) {
            return;
        }
        Optional<Cliente> existente = clienteRepository.findByEmpresaIdAndCpfCnpj(empresaId, cpfCnpj);
        if (existente.isPresent() && !existente.get().getId().equals(clienteIdAtual)) {
            throw new NegocioException("Já existe um cliente cadastrado com o CPF/CNPJ informado nesta empresa.");
        }
    }

    private String normalizarCpfCnpj(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() != 11 && digitos.length() != 14) {
            throw new NegocioException("CPF/CNPJ deve conter 11 ou 14 dígitos numéricos.");
        }
        return digitos;
    }

    private String normalizarEmailOpcional(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private Long exigirEmpresa() {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Operação de clientes exige usuário vinculado a uma empresa.");
        }
        return empresaId;
    }
}
