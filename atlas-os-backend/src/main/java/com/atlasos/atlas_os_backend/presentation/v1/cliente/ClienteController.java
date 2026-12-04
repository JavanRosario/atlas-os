package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import com.atlasos.atlas_os_backend.application.cliente.management.CadastroClienteService;
import com.atlasos.atlas_os_backend.domain.model.cliente.Cliente;
import com.atlasos.atlas_os_backend.infrastructure.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.SpringDocConfig;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(ApiBasePaths.CLIENTE_ROOT)
@RequiredArgsConstructor
@CheckSecurity.Autenticado
@Tag(name = "Clientes", description = "CRUD paginado e busca de clientes isolados por empresa")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public class ClienteController {

    private final CadastroClienteService cadastroClienteService;
    private final ClienteMapper clienteMapper;

    @Operation(summary = "Listar ou buscar clientes da empresa")
    @GetMapping
    public Page<ClienteResumoModel> listar(
            @RequestParam(required = false) String termo,
            @ParameterObject Pageable pageable
    ) {
        return cadastroClienteService.listar(termo, pageable)
                .map(clienteMapper::paraResumoModel);
    }

    @Operation(summary = "Buscar cliente por ID")
    @GetMapping("/{clienteId}")
    public ClienteResumoModel buscarPorId(@PathVariable Long clienteId) {
        return clienteMapper.paraResumoModel(cadastroClienteService.buscarOuFalhar(clienteId));
    }

    @Operation(summary = "Cadastrar cliente na empresa")
    @PostMapping
    public ResponseEntity<ClienteResumoModel> cadastrar(@Valid @RequestBody ClienteInput input) {
        Cliente salvo = cadastroClienteService.cadastrar(
                input.nome(), input.cpfCnpj(), input.telefone(), input.email(), input.observacoes());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(clienteMapper.paraResumoModel(salvo));
    }

    @Operation(summary = "Atualizar cliente da empresa")
    @PutMapping("/{clienteId}")
    public ClienteResumoModel atualizar(
            @PathVariable Long clienteId,
            @Valid @RequestBody ClienteInput input
    ) {
        Cliente atualizado = cadastroClienteService.atualizar(
                clienteId, input.nome(), input.cpfCnpj(), input.telefone(), input.email(), input.observacoes());
        return clienteMapper.paraResumoModel(atualizado);
    }
}
