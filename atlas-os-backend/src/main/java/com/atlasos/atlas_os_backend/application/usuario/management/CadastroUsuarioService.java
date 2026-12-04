package com.atlasos.atlas_os_backend.application.usuario.management;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CadastroUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final SecurityChecks securityChecks;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Usuario buscarOuFalhar(Long usuarioId) {
        if (securityChecks.isSuperAdmin()) {
            return usuarioRepository.buscarComEmpresaPorId(usuarioId)
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));
        }
        Long empresaId = exigirEmpresaDoAutenticado();
        return usuarioRepository.findByIdAndEmpresaId(usuarioId, empresaId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));
    }

    @Transactional(readOnly = true)
    public Page<Usuario> listar(Pageable pageable) {
        if (securityChecks.isSuperAdmin()) {
            return usuarioRepository.findAll(pageable);
        }
        Long empresaId = exigirEmpresaDoAutenticado();
        return usuarioRepository.findAllByEmpresaId(empresaId, pageable);
    }

    @Transactional
    public Usuario cadastrar(
            String nome,
            String email,
            String senhaPura,
            PerfilUsuario perfil,
            Long empresaIdInformada
    ) {
        validarPermissaoPerfil(perfil);
        Empresa empresa = resolverEmpresaParaCadastro(perfil, empresaIdInformada);
        validarDuplicidadeEmail(email, null);

        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(nome.strip());
        novoUsuario.setEmail(email);
        novoUsuario.setPerfil(perfil);
        novoUsuario.setEmpresa(empresa);
        novoUsuario.setSenha(passwordEncoder.encode(senhaPura));

        return usuarioRepository.save(novoUsuario);
    }

    @Transactional
    public Usuario atualizar(Long usuarioId, String nome, String email, PerfilUsuario novoPerfil) {
        Usuario usuario = buscarOuFalhar(usuarioId);
        validarPermissaoPerfil(usuario.getPerfil());
        validarPermissaoPerfil(novoPerfil);

        if (usuario.getPerfil().exigeEmpresa() != novoPerfil.exigeEmpresa()) {
            throw new NegocioException("Não é permitido alterar entre perfil global e perfil vinculado a empresa.");
        }

        // Valida duplicidade ANTES de mutar a entidade gerenciada, evitando auto-flush prematuro e merge com proxy LAZY
        validarDuplicidadeEmail(email, usuario.getId());

        usuario.setNome(nome.strip());
        usuario.setEmail(email);
        usuario.setPerfil(novoPerfil);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new NegocioException("Senha atual informada não coincide com a senha do usuário.");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    private void validarPermissaoPerfil(PerfilUsuario perfilAlvo) {
        if (securityChecks.isSuperAdmin()) {
            return;
        }
        if (!PerfilUsuario.GERENTE.podeGerenciar(perfilAlvo)) {
            throw new AccessDeniedException(
                    "Gerente não possui permissão para gerenciar usuário com perfil " + perfilAlvo + ".");
        }
    }

    private Empresa resolverEmpresaParaCadastro(PerfilUsuario perfil, Long empresaIdInformada) {
        if (!securityChecks.isSuperAdmin()) {
            Long empresaIdDoGerente = exigirEmpresaDoAutenticado();
            if (empresaIdInformada != null && !empresaIdInformada.equals(empresaIdDoGerente)) {
                throw new AccessDeniedException(
                        "Gerente não possui permissão para cadastrar usuário em outra empresa.");
            }
            return empresaRepository.findById(empresaIdDoGerente)
                    .orElseThrow(() -> new EmpresaNaoEncontradaException(empresaIdDoGerente));
        }
        if (!perfil.exigeEmpresa()) {
            return null;
        }
        if (empresaIdInformada == null) {
            throw new NegocioException("Identificador da empresa é obrigatório para o perfil " + perfil + ".");
        }
        return empresaRepository.findById(empresaIdInformada)
                .orElseThrow(() -> new EmpresaNaoEncontradaException(empresaIdInformada));
    }

    private void validarDuplicidadeEmail(String email, Long usuarioIdAtual) {
        Optional<Usuario> existente = usuarioRepository.buscarPorEmailNormalizado(email);
        if (existente.isPresent() && !existente.get().getId().equals(usuarioIdAtual)) {
            throw new NegocioException("Já existe um usuário cadastrado com o e-mail informado.");
        }
    }

    private Long exigirEmpresaDoAutenticado() {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Usuário autenticado não possui empresa vinculada.");
        }
        return empresaId;
    }
}
