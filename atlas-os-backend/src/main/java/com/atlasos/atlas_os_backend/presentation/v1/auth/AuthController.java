package com.atlasos.atlas_os_backend.presentation.v1.auth;

import com.atlasos.atlas_os_backend.application.auth.management.AutenticacaoService;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiBasePaths.AUTH_ROOT)
@RequiredArgsConstructor
public class AuthController implements AuthControllerOpenApi {

    private final AutenticacaoService autenticacaoService;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginInput input) {
        return TokenResponse.de(autenticacaoService.autenticar(input.email(), input.senha()));
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenInput input) {
        return TokenResponse.de(autenticacaoService.renovar(input.refreshToken()));
    }

    @PostMapping("/esqueci-senha")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void solicitarRedefinicaoSenha(@Valid @RequestBody EsqueciSenhaInput input) {
        autenticacaoService.solicitarRedefinicaoSenha(input.email());
    }

    @PostMapping("/redefinir-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redefinirSenha(@Valid @RequestBody RedefinirSenhaInput input) {
        autenticacaoService.redefinirSenha(input.token(), input.novaSenha());
    }
}
