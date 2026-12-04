package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.input.AparelhoAtualizacaoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.AparelhoInput;
import com.atlasos.atlas_os_backend.api.v1.model.AparelhoResumoModel;
import com.atlasos.atlas_os_backend.api.v1.model.ValidacaoImeiModel;
import com.atlasos.atlas_os_backend.core.springdoc.SpringDocConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Aparelhos", description = "CRUD de aparelhos vinculados ao cliente e ao catálogo global de celulares")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface AparelhoControllerOpenApi {

    @Operation(summary = "Listar aparelhos de um cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de aparelhos do cliente retornada"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado na empresa")
    })
    List<AparelhoResumoModel> listarPorCliente(
            @Parameter(description = "ID do cliente", example = "1", required = true)
            Long clienteId
    );

    @Operation(summary = "Buscar aparelho por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aparelho encontrado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Aparelho não encontrado na empresa")
    })
    AparelhoResumoModel buscarPorId(
            @Parameter(description = "ID do aparelho", example = "1", required = true)
            Long aparelhoId
    );

    @Operation(summary = "Cadastrar aparelho vinculado ao cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aparelho cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Cliente ou modelo do catálogo não encontrado")
    })
    ResponseEntity<AparelhoResumoModel> cadastrar(AparelhoInput input);

    @Operation(summary = "Atualizar aparelho")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aparelho atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Aparelho ou modelo do catálogo não encontrado")
    })
    AparelhoResumoModel atualizar(
            @Parameter(description = "ID do aparelho", example = "1", required = true)
            Long aparelhoId,
            AparelhoAtualizacaoInput input
    );

    @Operation(
            summary = "Validar IMEI (Luhn) e consultar situação de impedimento",
            description = "Executa validação matemática Luhn de 15 dígitos e consulta o gateway plugável de blacklist/impedimento."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado da validação de IMEI retornado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "422", description = "IMEI ausente")
    })
    ValidacaoImeiModel validarImei(
            @Parameter(description = "Número IMEI de 15 dígitos", example = "356938035643809", required = true)
            String imei
    );
}
