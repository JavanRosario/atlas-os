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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"senha", "empresa"})
public class Usuario implements UserDetails {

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

    public boolean isAdministrador() {
        return PerfilUsuario.ADMINISTRADOR.equals(this.perfil);
    }

    public boolean pertenceAEmpresa(Long empresaId) {
        return empresaId != null && this.empresa != null && empresaId.equals(this.empresa.getId());
    }
}
