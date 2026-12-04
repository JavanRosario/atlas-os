package com.atlasos.atlas_os_backend.core.security;

import com.atlasos.atlas_os_backend.api.exceptionhandler.TipoProblema;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.DelegatingJwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, CorsProperties.class})
public class ResourceServerConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public JwtEncoder jwtEncoder(JwtProperties properties) {
        SecretKey secretKey = criarChaveHmac(properties.secretKey());
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
    }

    @Bean
    @Primary
    public JwtDecoder accessJwtDecoder(JwtProperties properties) {
        return criarDecoderComTipo(properties, JwtTokenService.TIPO_ACCESS);
    }

    @Bean
    @Qualifier("refreshJwtDecoder")
    public JwtDecoder refreshJwtDecoder(JwtProperties properties) {
        return criarDecoderComTipo(properties, JwtTokenService.TIPO_REFRESH);
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesClaimConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesClaimConverter.setAuthoritiesClaimName(JwtTokenService.CLAIM_AUTHORITIES);
        authoritiesClaimConverter.setAuthorityPrefix("");

        JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

        DelegatingJwtGrantedAuthoritiesConverter delegatingConverter =
                new DelegatingJwtGrantedAuthoritiesConverter(List.of(authoritiesClaimConverter, scopeConverter));

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(delegatingConverter);
        return converter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(corsProperties.allowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", OAuth2SecurityChecksImpl.HEADER_EMPRESA_ID));
        config.setExposedHeaders(List.of("Location", "WWW-Authenticate"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtDecoder accessJwtDecoder,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            SecurityChecks securityChecks,
            ObjectMapper objectMapper
    ) throws Exception {
        AssinaturaAtivaFilter assinaturaAtivaFilter = new AssinaturaAtivaFilter(securityChecks, objectMapper);

        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(
                                "/",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                ApiBasePaths.AUTH_ROOT + "/login",
                                ApiBasePaths.AUTH_ROOT + "/refresh",
                                ApiBasePaths.AUTH_ROOT + "/esqueci-senha",
                                ApiBasePaths.AUTH_ROOT + "/redefinir-senha",
                                ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/{codigoPublico}/aprovar",
                                ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/{codigoPublico}/reprovar"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET,
                                ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/{codigoPublico}"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .decoder(accessJwtDecoder)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter)
                        )
                        .authenticationEntryPoint((request, response, ex) ->
                                escreverProblemDetail(
                                        response,
                                        objectMapper,
                                        HttpStatus.UNAUTHORIZED,
                                        TipoProblema.NAO_AUTENTICADO,
                                        "Token de acesso ausente, inválido ou expirado.",
                                        request.getRequestURI()
                                ))
                        .accessDeniedHandler((request, response, deniedEx) ->
                                escreverProblemDetail(
                                        response,
                                        objectMapper,
                                        HttpStatus.FORBIDDEN,
                                        TipoProblema.ACESSO_NEGADO,
                                        "Você não possui permissão para acessar este recurso.",
                                        request.getRequestURI()
                                ))
                )
                .addFilterAfter(assinaturaAtivaFilter, BearerTokenAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authEx) ->
                                escreverProblemDetail(
                                        response,
                                        objectMapper,
                                        HttpStatus.UNAUTHORIZED,
                                        TipoProblema.NAO_AUTENTICADO,
                                        "Autenticação obrigatória para acessar este recurso.",
                                        request.getRequestURI()
                                ))
                        .accessDeniedHandler((request, response, deniedEx) ->
                                escreverProblemDetail(
                                        response,
                                        objectMapper,
                                        HttpStatus.FORBIDDEN,
                                        TipoProblema.ACESSO_NEGADO,
                                        "Você não possui permissão para acessar este recurso.",
                                        request.getRequestURI()
                                ))
                )
                .build();
    }

    private JwtDecoder criarDecoderComTipo(JwtProperties properties, String tipoEsperado) {
        SecretKey secretKey = criarChaveHmac(properties.secretKey());
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> validadorPadrao = JwtValidators.createDefaultWithIssuer(properties.issuer());
        OAuth2TokenValidator<Jwt> validadorTipo = jwt -> {
            String tipo = jwt.getClaimAsString(JwtTokenService.CLAIM_TOKEN_TYPE);
            if (tipoEsperado.equals(tipo)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Tipo de token inválido para esta operação.", null));
        };

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(validadorPadrao, validadorTipo));
        return decoder;
    }

    private SecretKey criarChaveHmac(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    private void escreverProblemDetail(
            HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpStatus status,
            TipoProblema tipo,
            String detalhe,
            String requestUri
    ) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setTitle(tipo.getTitulo());
        problem.setType(tipo.getUri());
        try {
            problem.setInstance(new URI(null, null, requestUri, null));
        } catch (Exception ignored) {
            // Ignora URI malformada no cabeçalho de erro
        }
        problem.setProperty("timestamp", Instant.now());

        response.setStatus(status.value());
        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), problem);
    }
}
