package com.atlasos.atlas_os_backend.application.celular.query;

import com.atlasos.atlas_os_backend.domain.model.celular.Celular;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CelularQueryService {

    Celular buscarOuFalhar(Long id);

    List<Celular> buscarPorFabricante(String fabricante);

    List<Celular> listar();

    Page<Celular> buscarPaginado(CelularFiltro filtro, Pageable pageable);
}
