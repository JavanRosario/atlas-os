package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.exception.EmpresaNaoEncontradaException;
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
        cliente.setObservacoes(observacoes != null && !observacoes.isBlank() ? observacoes.strip() : null);

        Cliente salvo = clienteRepository.save(cliente);
        log.info("Cliente cadastrado: clienteId={} empresaId={}", salvo.getId(), empresaId);
        return salvo;
    }

    @Transactional
    public Cliente atualizar(Long clienteId, String nome, String cpfCnpjBruto, String telefone, String email, String observacoes) {
        Long empresaId = exigirEmpresa();
        Cliente cliente = buscarOuFalhar(clienteId);

        String cpfCnpj = normalizarCpfCnpj(cpfCnpjBruto);
        validarDuplicidadeCpfCnpj(empresaId, cpfCnpj, cliente.getId());

        cliente.setNome(nome.strip());
        cliente.setCpfCnpj(cpfCnpj);
        cliente.setTelefone(telefone.strip());
        cliente.setEmail(normalizarEmailOpcional(email));
        cliente.setObservacoes(observacoes != null && !observacoes.isBlank() ? observacoes.strip() : null);

        Cliente atualizado = clienteRepository.save(cliente);
        log.info("Cliente atualizado: clienteId={} empresaId={}", atualizado.getId(), empresaId);
        return atualizado;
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
