package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.Cliente;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByIdAndEmpresaId(Long id, Long empresaId);

    Optional<Cliente> findByEmpresaIdAndCpfCnpj(Long empresaId, String cpfCnpj);

    Page<Cliente> findAllByEmpresaId(Long empresaId, Pageable pageable);

    @Query("""
            select c from Cliente c
            where c.empresa.id = :empresaId
              and (
                  lower(c.nome) like lower(concat('%', :termo, '%'))
                  or lower(coalesce(c.email, '')) like lower(concat('%', :termo, '%'))
                  or coalesce(c.cpfCnpj, '') like concat('%', :termo, '%')
                  or c.telefone like concat('%', :termo, '%')
              )
            """)
    Page<Cliente> buscarPorEmpresaETermo(
            @Param("empresaId") Long empresaId,
            @Param("termo") String termo,
            Pageable pageable
    );
}
