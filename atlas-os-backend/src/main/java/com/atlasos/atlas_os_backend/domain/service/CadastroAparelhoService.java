package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.exception.CelularNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.CelularRepository;
import com.atlasos.atlas_os_backend.domain.model.Aparelho;
import com.atlasos.atlas_os_backend.domain.exception.AparelhoNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.AparelhoRepository;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CadastroAparelhoService {

    private final AparelhoRepository aparelhoRepository;
    private final ClienteRepository clienteRepository;
    private final CelularRepository celularRepository;
    private final SecurityChecks securityChecks;
    private final ConsultaImeiGateway consultaImeiGateway;

    @Transactional(readOnly = true)
    public ConsultaImeiGateway.ResultadoConsultaImei validarImei(String imeiBruto) {
        exigirEmpresa();
        if (imeiBruto != null && imeiBruto.length() > 30) {
            throw new NegocioException("IMEI informado excede o limite máximo permitido.");
        }
        String normalizado = ValidadorImei.normalizar(imeiBruto);
        if (normalizado == null) {
            throw new NegocioException("Informe o IMEI para validação.");
        }
        return consultaImeiGateway.consultar(normalizado);
    }

    @Transactional(readOnly = true)
    public List<Aparelho> listarPorCliente(Long clienteId) {
        Long empresaId = exigirEmpresa();
        clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));
        return aparelhoRepository.findAllByClienteIdAndEmpresaIdOrderByIdDesc(clienteId, empresaId);
    }

    @Transactional(readOnly = true)
    public Aparelho buscarOuFalhar(Long aparelhoId) {
        Long empresaId = exigirEmpresa();
        return aparelhoRepository.findByIdAndEmpresaId(aparelhoId, empresaId)
                .orElseThrow(() -> new AparelhoNaoEncontradoException(aparelhoId));
    }

    @Transactional
    public Aparelho cadastrar(
            Long clienteId,
            Long celularId,
            String marca,
            String modelo,
            String imei,
            String numeroSerie,
            String cor,
            String observacoes
    ) {
        Long empresaId = exigirEmpresa();
        Cliente cliente = clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));

        Celular celularCatalogo = resolverCelularCatalogo(celularId);
        String marcaFinal = resolverTextoComFallback(marca, celularCatalogo != null ? celularCatalogo.getFabricante() : null, "Marca");
        String modeloFinal = resolverTextoComFallback(modelo, celularCatalogo != null ? celularCatalogo.getModelo() : null, "Modelo");

        Aparelho aparelho = new Aparelho();
        aparelho.setEmpresa(cliente.getEmpresa());
        aparelho.setCliente(cliente);
        aparelho.setCelularCatalogo(celularCatalogo);
        aparelho.setMarca(marcaFinal);
        aparelho.setModelo(modeloFinal);
        aparelho.setImei(ValidadorImei.validarOuFalhar(imei));
        aparelho.setNumeroSerie(limparOpcional(numeroSerie));
        aparelho.setCor(limparOpcional(cor));
        aparelho.setObservacoes(limparOpcional(observacoes));

        Aparelho salvo = aparelhoRepository.save(aparelho);
        log.info("Aparelho cadastrado: aparelhoId={} catalogoId={}", salvo.getId(), celularId);
        return salvo;
    }

    @Transactional
    public Aparelho atualizar(
            Long aparelhoId,
            Long celularId,
            String marca,
            String modelo,
            String imei,
            String numeroSerie,
            String cor,
            String observacoes
    ) {
        Aparelho aparelho = buscarOuFalhar(aparelhoId);
        Celular celularCatalogo = resolverCelularCatalogo(celularId);

        aparelho.setCelularCatalogo(celularCatalogo);
        aparelho.setMarca(resolverTextoComFallback(marca, celularCatalogo != null ? celularCatalogo.getFabricante() : null, "Marca"));
        aparelho.setModelo(resolverTextoComFallback(modelo, celularCatalogo != null ? celularCatalogo.getModelo() : null, "Modelo"));
        aparelho.setImei(ValidadorImei.validarOuFalhar(imei));
        aparelho.setNumeroSerie(limparOpcional(numeroSerie));
        aparelho.setCor(limparOpcional(cor));
        aparelho.setObservacoes(limparOpcional(observacoes));

        Aparelho salvo = aparelhoRepository.save(aparelho);
        log.info("Aparelho cadastrado: aparelhoId={} catalogoId={}", salvo.getId(), celularId);
        return salvo;
    }

    private Celular resolverCelularCatalogo(Long celularId) {
        if (celularId == null) {
            return null;
        }
        return celularRepository.findById(celularId)
                .orElseThrow(() -> new CelularNaoEncontradoException(celularId));
    }

    private String resolverTextoComFallback(String informado, String fallbackCatalogo, String nomeCampo) {
        if (informado != null && !informado.isBlank()) {
            return informado.strip();
        }
        if (fallbackCatalogo != null && !fallbackCatalogo.isBlank()) {
            return fallbackCatalogo.strip();
        }
        throw new NegocioException(nomeCampo + " do aparelho é obrigatório.");
    }

    private String limparOpcional(String valor) {
        return valor != null && !valor.isBlank() ? valor.strip() : null;
    }

    private Long exigirEmpresa() {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Operação de aparelhos exige usuário vinculado a uma empresa.");
        }
        return empresaId;
    }
}
