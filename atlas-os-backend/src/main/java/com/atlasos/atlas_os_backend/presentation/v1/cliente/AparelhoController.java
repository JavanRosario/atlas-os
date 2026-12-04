package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import com.atlasos.atlas_os_backend.application.cliente.management.CadastroAparelhoService;
import com.atlasos.atlas_os_backend.domain.model.cliente.Aparelho;
import com.atlasos.atlas_os_backend.infrastructure.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.SpringDocConfig;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Aparelhos", description = "CRUD de aparelhos vinculados ao cliente e ao catálogo global de celulares")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public class AparelhoController {

    private final CadastroAparelhoService cadastroAparelhoService;
    private final AparelhoMapper aparelhoMapper;

    @Operation(summary = "Listar aparelhos de um cliente")
    @GetMapping
    public List<AparelhoResumoModel> listarPorCliente(@RequestParam Long clienteId) {
        return cadastroAparelhoService.listarPorCliente(clienteId).stream()
                .map(aparelhoMapper::paraResumoModel)
                .toList();
    }

    @Operation(summary = "Buscar aparelho por ID")
    @GetMapping("/{aparelhoId}")
    public AparelhoResumoModel buscarPorId(@PathVariable Long aparelhoId) {
        return aparelhoMapper.paraResumoModel(cadastroAparelhoService.buscarOuFalhar(aparelhoId));
    }

    @Operation(summary = "Cadastrar aparelho vinculado ao cliente")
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

    @Operation(summary = "Atualizar aparelho")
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
}
