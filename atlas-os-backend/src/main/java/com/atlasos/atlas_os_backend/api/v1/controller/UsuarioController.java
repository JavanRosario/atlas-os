package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.model.input.AlteracaoSenhaInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.UsuarioAtualizacaoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.UsuarioInput;
import com.atlasos.atlas_os_backend.api.v1.model.UsuarioResumoModel;
import com.atlasos.atlas_os_backend.api.v1.mapper.UsuarioMapper;
import com.atlasos.atlas_os_backend.api.v1.openapi.UsuarioControllerOpenApi;

import com.atlasos.atlas_os_backend.domain.service.CadastroUsuarioService;
import com.atlasos.atlas_os_backend.domain.model.Usuario;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(ApiBasePaths.USUARIO_ROOT)
@RequiredArgsConstructor
public class UsuarioController implements UsuarioControllerOpenApi {

    private final CadastroUsuarioService cadastroUsuarioService;
    private final UsuarioMapper usuarioMapper;

    @Override
    @CheckSecurity.Usuarios.PodeGerenciarEmpresaAtual
    @GetMapping
    public Page<UsuarioResumoModel> listar(@ParameterObject Pageable pageable) {
        return cadastroUsuarioService.listar(pageable)
                .map(usuarioMapper::paraResumoModel);
    }

    @Override
    @CheckSecurity.Usuarios.PodeGerenciarEmpresaAtual
    @GetMapping("/{usuarioId}")
    public UsuarioResumoModel buscarPorId(@PathVariable Long usuarioId) {
        return usuarioMapper.paraResumoModel(cadastroUsuarioService.buscarOuFalhar(usuarioId));
    }

    @Override
    @CheckSecurity.Usuarios.PodeGerenciarEmpresaAtual
    @PostMapping
    public ResponseEntity<UsuarioResumoModel> cadastrar(@Valid @RequestBody UsuarioInput input) {
        Usuario salvo = cadastroUsuarioService.cadastrar(
                input.nome(),
                input.email(),
                input.senha(),
                input.perfil(),
                input.empresaId()
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(usuarioMapper.paraResumoModel(salvo));
    }

    @Override
    @CheckSecurity.Usuarios.PodeGerenciarEmpresaAtual
    @PutMapping("/{usuarioId}")
    public UsuarioResumoModel atualizar(
            @PathVariable Long usuarioId,
            @Valid @RequestBody UsuarioAtualizacaoInput input
    ) {
        Usuario atualizado = cadastroUsuarioService.atualizar(
                usuarioId,
                input.nome(),
                input.email(),
                input.perfil()
        );
        return usuarioMapper.paraResumoModel(atualizado);
    }

    @Override
    @CheckSecurity.Usuarios.PodeAlterarPropriaSenha
    @PutMapping("/{usuarioId}/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(
            @PathVariable Long usuarioId,
            @Valid @RequestBody AlteracaoSenhaInput input
    ) {
        cadastroUsuarioService.alterarSenha(usuarioId, input.senhaAtual(), input.novaSenha());
    }
}
