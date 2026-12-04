package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.model.input.EmpresaAtualizacaoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.EmpresaCadastroInput;
import com.atlasos.atlas_os_backend.api.v1.model.EmpresaResumoModel;
import com.atlasos.atlas_os_backend.api.v1.mapper.EmpresaMapper;
import com.atlasos.atlas_os_backend.api.v1.openapi.EmpresaControllerOpenApi;

import com.atlasos.atlas_os_backend.domain.service.CadastroEmpresaService;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(ApiBasePaths.EMPRESA_ROOT)
@RequiredArgsConstructor
@CheckSecurity.SuperAdmin
public class EmpresaController implements EmpresaControllerOpenApi {

    private final CadastroEmpresaService cadastroEmpresaService;
    private final EmpresaMapper empresaMapper;

    @Override
    @GetMapping
    public Page<EmpresaResumoModel> listar(@ParameterObject Pageable pageable) {
        return cadastroEmpresaService.listar(pageable)
                .map(empresaMapper::paraResumoModel);
    }

    @Override
    @GetMapping("/{empresaId}")
    public EmpresaResumoModel buscarPorId(@PathVariable Long empresaId) {
        return empresaMapper.paraResumoModel(cadastroEmpresaService.buscarOuFalhar(empresaId));
    }

    @Override
    @PostMapping
    public ResponseEntity<EmpresaResumoModel> cadastrar(@Valid @RequestBody EmpresaCadastroInput input) {
        boolean ativa = input.statusAssinatura() == null || input.statusAssinatura();
        var resultado = cadastroEmpresaService.cadastrarComGerenteInicial(
                input.nomeFantasia(),
                input.cnpj(),
                input.telefone(),
                input.logoUrl(),
                ativa,
                input.validade(),
                input.gerenteInicial().nome(),
                input.gerenteInicial().email(),
                input.gerenteInicial().senha()
        );

        Empresa salva = resultado.empresa();
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salva.getId())
                .toUri();
        return ResponseEntity.created(location).body(empresaMapper.paraResumoModel(salva));
    }

    @Override
    @PutMapping("/{empresaId}")
    public EmpresaResumoModel atualizar(
            @PathVariable Long empresaId,
            @Valid @RequestBody EmpresaAtualizacaoInput input
    ) {
        Empresa atualizada = cadastroEmpresaService.atualizar(
                empresaId,
                input.nomeFantasia(),
                input.cnpj(),
                input.telefone(),
                input.logoUrl(),
                input.statusAssinatura(),
                input.validade()
        );
        return empresaMapper.paraResumoModel(atualizada);
    }
}
