package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.api.v1.mapper.CelularMapper;
import com.atlasos.atlas_os_backend.api.v1.model.CelularDto;
import com.atlasos.atlas_os_backend.api.v1.openapi.CelularControllerOpenApi;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.service.CelularQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiBasePaths.CELULAR_ROOT)
@RequiredArgsConstructor
public class CelularController implements CelularControllerOpenApi {

    private final CelularQueryService celularQueryService;
    private final CelularMapper celularMapper;

    @Override
    @CheckSecurity.Celulares.PodeConsultar
    @GetMapping
    public List<CelularDto> listar(@RequestParam String fabricante) {
        return celularMapper.paraListaDto(celularQueryService.buscarPorFabricante(fabricante));
    }

    @Override
    @CheckSecurity.Celulares.PodeConsultar
    @GetMapping("/{id}")
    public CelularDto buscarPorId(@PathVariable Long id) {
        return celularMapper.paraDto(celularQueryService.buscarOuFalhar(id));
    }

    @Override
    @CheckSecurity.Celulares.PodeConsultar
    @GetMapping("/fabricante-paginado")
    public Page<CelularDto> buscarPaginado(Pageable pageable, @Valid CelularFiltro filtro) {
        return celularQueryService.buscarPaginado(filtro, pageable)
                .map(celularMapper::paraDto);
    }

    @Override
    @CheckSecurity.Celulares.PodeConsultar
    @GetMapping("/marcas")
    public List<String> listarMarcas() {
        return celularQueryService.listarMarcas();
    }
}
