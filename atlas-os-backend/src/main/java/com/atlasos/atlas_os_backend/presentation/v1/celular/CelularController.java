package com.atlasos.atlas_os_backend.presentation.v1.celular;

import com.atlasos.atlas_os_backend.application.celular.query.CelularFiltro;
import com.atlasos.atlas_os_backend.application.celular.query.CelularQueryService;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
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

    @GetMapping
    public List<CelularDto> listar(@RequestParam String fabricante) {
        return celularMapper.paraListaDto(celularQueryService.buscarPorFabricante(fabricante));
    }

    @GetMapping("/{id}")
    public CelularDto buscarPorId(@PathVariable Long id) {
        return celularMapper.paraDto(celularQueryService.buscarOuFalhar(id));
    }

    @GetMapping("/fabricante-paginado")
    public Page<CelularDto> buscarPaginado(
            @ParameterObject Pageable pageable,
            @ParameterObject CelularFiltro filtro) {
        return celularQueryService.buscarPaginado(filtro, pageable)
                .map(celularMapper::paraDto);
    }
}
