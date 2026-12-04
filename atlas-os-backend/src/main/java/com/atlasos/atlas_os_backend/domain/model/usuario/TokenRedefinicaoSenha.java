package com.atlasos.atlas_os_backend.domain.model.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "token_redefinicao_senha")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class TokenRedefinicaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    @Column(name = "cd_token_redefinicao_senha")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "nm_token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "dt_expira_em", nullable = false)
    private OffsetDateTime expiraEm;

    @Column(name = "dt_usado_em")
    private OffsetDateTime usadoEm;

    @Column(name = "dt_criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    private TokenRedefinicaoSenha(
            Usuario usuario,
            String tokenHash,
            OffsetDateTime expiraEm,
            OffsetDateTime criadoEm
    ) {
        this.usuario = Objects.requireNonNull(usuario, "Usuário é obrigatório.");
        this.tokenHash = Objects.requireNonNull(tokenHash, "Hash do token é obrigatório.");
        this.expiraEm = Objects.requireNonNull(expiraEm, "Data de expiração é obrigatória.");
        this.criadoEm = Objects.requireNonNull(criadoEm, "Data de criação é obrigatória.");
        if (!expiraEm.isAfter(criadoEm)) {
            throw new IllegalArgumentException("Data de expiração deve ser posterior à criação.");
        }
    }

    public static TokenRedefinicaoSenha criar(
            Usuario usuario,
            String tokenHash,
            OffsetDateTime expiraEm,
            OffsetDateTime agora
    ) {
        return new TokenRedefinicaoSenha(usuario, tokenHash, expiraEm, agora);
    }

    public boolean estaExpirado(OffsetDateTime agora) {
        Objects.requireNonNull(agora, "Instante atual é obrigatório.");
        return !expiraEm.isAfter(agora);
    }

    public boolean foiUsado() {
        return usadoEm != null;
    }

    public boolean estaValido(OffsetDateTime agora) {
        return !foiUsado() && !estaExpirado(agora);
    }

    public void marcarComoUsado(OffsetDateTime agora) {
        Objects.requireNonNull(agora, "Instante de uso é obrigatório.");
        if (foiUsado()) {
            throw new IllegalStateException("Token de redefinição de senha já foi utilizado.");
        }
        this.usadoEm = agora;
    }
}
