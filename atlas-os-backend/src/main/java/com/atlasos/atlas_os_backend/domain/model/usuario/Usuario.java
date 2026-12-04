package com.atlasos.atlas_os_backend.domain.model.usuario;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Usuário autenticável da plataforma ({@link UserDetails}).
 * <p>
 * Em {@code @PrePersist}/{@code @PreUpdate}, garante normalização canônica do e-mail e
 * invariantes de isolamento multi-tenant entre {@link PerfilUsuario} e {@link Empresa}.
 */
@Entity
@Table(
        name = "usuario",
        uniqueConstraints = @UniqueConstraint(name = "uk_usuario_email", columnNames = "nm_email"),
        indexes = @Index(name = "idx_usuario_empresa_id", columnList = "empresa_id")
)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = {"id", "perfil"})
public class Usuario implements UserDetails {

    private static final Pattern ESPACOS_EXTREMIDADES =
            Pattern.compile("^[\\s\\p{Z}\\uFEFF]+|[\\s\\p{Z}\\uFEFF]+$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "cd_usuario")
    private Long id;

    @Column(name = "nm_nome", nullable = false, length = 155)
    private String nome;

    @Column(name = "nm_email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "nm_password", nullable = false, length = 155)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(name = "nm_role", nullable = false, length = 20)
    private PerfilUsuario perfil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;

    /**
     * Retorna a autoridade {@code ROLE_*} do perfil ou coleção vazia se {@link #perfil} for nulo.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return perfil == null ? List.of() : List.of(perfil.paraAutoridade());
    }

    @Override
    public String getPassword() {
        return this.senha;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    /**
     * Aplica normalização canônica via {@link #normalizarEmail(String)} antes de atribuir o campo;
     * entradas compostas apenas por espaços resultam em {@code null}.
     */
    public void setEmail(String email) {
        this.email = normalizarEmail(email);
    }

    /**
     * Normaliza o e-mail para forma canônica com {@link Locale#ROOT}, removendo nas extremidades
     * espaços ASCII, separadores Unicode ({@code \p{Z}}, incluindo NBSP {@code \u00A0} que
     * {@link String#strip()} não remove) e BOM ({@code \uFEFF}).
     *
     * @param email endereço de e-mail bruto
     * @return e-mail em minúsculas pronto para índice único, ou {@code null} se nulo ou vazio após limpeza
     */
    public static String normalizarEmail(String email) {
        if (email == null) {
            return null;
        }
        String normalizado = ESPACOS_EXTREMIDADES.matcher(email).replaceAll("").toLowerCase(Locale.ROOT);
        return normalizado.isEmpty() ? null : normalizado;
    }

    @PrePersist
    @PreUpdate
    private void validarInvariantes() {
        this.email = normalizarEmail(this.email);
        if (this.perfil == null) {
            throw new IllegalStateException("Perfil do usuário é obrigatório.");
        }
        if (this.perfil.exigeEmpresa() && this.empresa == null) {
            throw new IllegalStateException(
                    "Usuário com perfil " + this.perfil + " deve estar vinculado a uma empresa.");
        }
        if (!this.perfil.exigeEmpresa() && this.empresa != null) {
            throw new IllegalStateException("SUPER_ADMIN não pode estar vinculado a uma empresa específica.");
        }
    }

    public boolean isSuperAdmin() {
        return PerfilUsuario.SUPER_ADMIN.equals(this.perfil);
    }

    /**
     * Verifica vínculo com a empresa informada para isolamento multi-tenant.
     * Usuários {@link PerfilUsuario#SUPER_ADMIN} nunca pertencem a uma empresa específica (retorna {@code false}).
     *
     * @param empresaId identificador da empresa alvo
     * @return {@code true} somente quando não for {@code SUPER_ADMIN} e o ID coincidir com {@link #empresa}
     */
    public boolean pertenceAEmpresa(Long empresaId) {
        if (isSuperAdmin() || empresaId == null || this.empresa == null) {
            return false;
        }
        return empresaId.equals(this.empresa.getId());
    }
}
