package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.api.v1.model.ClientePerfil360Model;
import com.atlasos.atlas_os_backend.api.v1.model.input.AvaliacaoClienteInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.ClienteInput;
import com.atlasos.atlas_os_backend.api.v1.model.ClienteResumoModel;
import com.atlasos.atlas_os_backend.api.v1.mapper.ClienteMapper;
import com.atlasos.atlas_os_backend.api.v1.openapi.ClienteControllerOpenApi;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.service.CadastroClienteService;
import com.atlasos.atlas_os_backend.domain.service.ClientePerfil360QueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
public class ClienteController implements ClienteControllerOpenApi {

    private final CadastroClienteService cadastroClienteService;
    private final ClientePerfil360QueryService clientePerfil360QueryService;
    private final ClienteMapper clienteMapper;

    @Override
    @GetMapping
    public Page<ClienteResumoModel> listar(
            @RequestParam(required = false) String termo,
            Pageable pageable
    ) {
        return cadastroClienteService.listar(termo, pageable)
                .map(clienteMapper::paraResumoModel);
    }

    @Override
    @GetMapping("/{clienteId}")
    public ClienteResumoModel buscarPorId(@PathVariable Long clienteId) {
        return clienteMapper.paraResumoModel(cadastroClienteService.buscarOuFalhar(clienteId));
    }

    @Override
    @PostMapping
    public ResponseEntity<ClienteResumoModel> cadastrar(@Valid @RequestBody ClienteInput input) {
        Cliente salvo = cadastroClienteService.cadastrar(
                input.nome(),
                input.cpfCnpj(),
                input.telefone(),
                input.email(),
                input.observacoes(),
                input.endereco() != null ? input.endereco().paraDominio() : null
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(clienteMapper.paraResumoModel(salvo));
    }

    @Override
    @PutMapping("/{clienteId}")
    public ClienteResumoModel atualizar(
            @PathVariable Long clienteId,
            @Valid @RequestBody ClienteInput input
    ) {
        Cliente atualizado = cadastroClienteService.atualizar(
                clienteId,
                input.nome(),
                input.cpfCnpj(),
                input.telefone(),
                input.email(),
                input.observacoes(),
                input.endereco() != null ? input.endereco().paraDominio() : null
        );
        return clienteMapper.paraResumoModel(atualizado);
    }

    @Override
    @GetMapping("/{clienteId}/perfil-360")
    public ClientePerfil360Model buscarPerfil360(@PathVariable Long clienteId) {
        return clientePerfil360QueryService.buscarPerfil360(clienteId);
    }

    @Override
    @PutMapping("/{clienteId}/avaliacao")
    public ClienteResumoModel atualizarAvaliacao(
            @PathVariable Long clienteId,
            @Valid @RequestBody AvaliacaoClienteInput input
    ) {
        Cliente atualizado = cadastroClienteService.atualizarAvaliacao(
                clienteId, input.avaliacaoGeral(), input.observacaoAvaliacao());
        return clienteMapper.paraResumoModel(atualizado);
    }
}
