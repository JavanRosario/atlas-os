package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.Celular;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CelularRepository extends JpaRepository<Celular, Long>, JpaSpecificationExecutor<Celular> {

    List<Celular> findByFabricanteOrderByDataLancamentoAsc(String fabricante);

    @Query("SELECT DISTINCT c.fabricante FROM Celular c WHERE c.fabricante IS NOT NULL AND TRIM(c.fabricante) <> '' ORDER BY c.fabricante ASC")
    List<String> listarFabricantesDistintos();
}
