package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.api.v1.model.input.AparelhoAtualizacaoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.AparelhoInput;
import com.atlasos.atlas_os_backend.api.v1.model.AparelhoResumoModel;
import com.atlasos.atlas_os_backend.api.v1.model.ValidacaoImeiModel;
import com.atlasos.atlas_os_backend.api.v1.mapper.AparelhoMapper;
import com.atlasos.atlas_os_backend.api.v1.openapi.AparelhoControllerOpenApi;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.domain.model.Aparelho;
import com.atlasos.atlas_os_backend.domain.service.CadastroAparelhoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiBasePaths.APARELHO_ROOT)
@RequiredArgsConstructor
@CheckSecurity.Autenticado
public class AparelhoController implements AparelhoControllerOpenApi {

    private final CadastroAparelhoService cadastroAparelhoService;
    private final AparelhoMapper aparelhoMapper;

    @Override
    @GetMapping
    public List<AparelhoResumoModel> listarPorCliente(@RequestParam Long clienteId) {
        return cadastroAparelhoService.listarPorCliente(clienteId).stream()
                .map(aparelhoMapper::paraResumoModel)
                .toList();
    }

    @Override
    @GetMapping("/{aparelhoId}")
    public AparelhoResumoModel buscarPorId(@PathVariable Long aparelhoId) {
        return aparelhoMapper.paraResumoModel(cadastroAparelhoService.buscarOuFalhar(aparelhoId));
    }

    @Override
    @PostMapping
    public ResponseEntity<AparelhoResumoModel> cadastrar(@Valid @RequestBody AparelhoInput input) {
        Aparelho salvo = cadastroAparelhoService.cadastrar(
                input.clienteId(),
                input.celularId(),
                input.marca(),
                input.modelo(),
                input.imei(),
                input.numeroSerie(),
                input.cor(),
                input.observacoes()
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(aparelhoMapper.paraResumoModel(salvo));
    }

    @Override
    @PutMapping("/{aparelhoId}")
    public AparelhoResumoModel atualizar(
            @PathVariable Long aparelhoId,
            @Valid @RequestBody AparelhoAtualizacaoInput input
    ) {
        Aparelho atualizado = cadastroAparelhoService.atualizar(
                aparelhoId,
                input.celularId(),
                input.marca(),
                input.modelo(),
                input.imei(),
                input.numeroSerie(),
                input.cor(),
                input.observacoes()
        );
        return aparelhoMapper.paraResumoModel(atualizado);
    }

    @Override
    @GetMapping("/validar-imei")
    public ValidacaoImeiModel validarImei(@RequestParam String imei) {
        return ValidacaoImeiModel.de(cadastroAparelhoService.validarImei(imei));
    }
}
