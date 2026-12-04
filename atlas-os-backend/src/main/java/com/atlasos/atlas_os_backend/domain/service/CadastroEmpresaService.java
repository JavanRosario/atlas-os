package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.exception.EmpresaNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.Usuario;
import com.atlasos.atlas_os_backend.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CadastroEmpresaService {

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<Empresa> listar(Pageable pageable) {
        return empresaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Empresa buscarOuFalhar(Long empresaId) {
        return empresaRepository.findById(empresaId)
                .orElseThrow(() -> new EmpresaNaoEncontradaException(empresaId));
    }

    @Transactional
    public ResultadoOnboardingEmpresa cadastrarComGerenteInicial(
            String nomeFantasia,
            String cnpjBruto,
            String telefone,
            String logoUrl,
            boolean statusAssinatura,
            Instant validade,
            String nomeGerente,
            String emailGerente,
            String senhaGerente
    ) {
        String cnpj = normalizarCnpj(cnpjBruto);
        validarDuplicidadeCnpj(cnpj, null);

        if (usuarioRepository.existePorEmailNormalizado(emailGerente)) {
            throw new NegocioException("Já existe um usuário cadastrado com o e-mail informado para o gerente.");
        }

        Empresa empresa = new Empresa();
        empresa.setNomeFantasia(nomeFantasia.strip());
        empresa.setCnpj(cnpj);
        empresa.setTelefone(telefone != null ? telefone.strip() : null);
        empresa.setLogoUrl(logoUrl != null && !logoUrl.isBlank() ? logoUrl.strip() : null);
        empresa.setStatusAssinatura(statusAssinatura);
        empresa.setValidade(validade);
        Empresa empresaSalva = empresaRepository.save(empresa);

        Usuario gerente = new Usuario();
        gerente.setNome(nomeGerente.strip());
        gerente.setEmail(emailGerente);
        gerente.setSenha(passwordEncoder.encode(senhaGerente));
        gerente.setPerfil(PerfilUsuario.GERENTE);
        gerente.setEmpresa(empresaSalva);
        Usuario gerenteSalvo = usuarioRepository.save(gerente);
        log.info("Onboarding SaaS concluído: empresaId={} gerenteId={}", empresaSalva.getId(), gerenteSalvo.getId());

        return new ResultadoOnboardingEmpresa(empresaSalva, gerenteSalvo);
    }

    @Transactional
    public Empresa atualizar(
            Long empresaId,
            String nomeFantasia,
            String cnpjBruto,
            String telefone,
            String logoUrl,
            boolean statusAssinatura,
            Instant validade
    ) {
        Empresa empresa = buscarOuFalhar(empresaId);
        String cnpj = normalizarCnpj(cnpjBruto);
        validarDuplicidadeCnpj(cnpj, empresa.getId());

        empresa.setNomeFantasia(nomeFantasia.strip());
        empresa.setCnpj(cnpj);
        empresa.setTelefone(telefone != null ? telefone.strip() : null);
        empresa.setLogoUrl(logoUrl != null && !logoUrl.isBlank() ? logoUrl.strip() : null);
        empresa.setStatusAssinatura(statusAssinatura);
        empresa.setValidade(validade);

        return empresaRepository.save(empresa);
    }

    private String normalizarCnpj(String cnpjBruto) {
        if (cnpjBruto == null) {
            throw new NegocioException("CNPJ é obrigatório.");
        }
        String digitos = cnpjBruto.replaceAll("\\D", "");
        if (digitos.length() != 14) {
            throw new NegocioException("CNPJ deve conter exatamente 14 dígitos numéricos.");
        }
        return digitos;
    }

    private void validarDuplicidadeCnpj(String cnpj, Long empresaIdAtual) {
        Optional<Empresa> existente = empresaRepository.findByCnpj(cnpj);
        if (existente.isPresent() && !existente.get().getId().equals(empresaIdAtual)) {
            throw new NegocioException("Já existe uma empresa cadastrada com o CNPJ informado.");
        }
    }

    public record ResultadoOnboardingEmpresa(Empresa empresa, Usuario gerenteInicial) {
    }
}
