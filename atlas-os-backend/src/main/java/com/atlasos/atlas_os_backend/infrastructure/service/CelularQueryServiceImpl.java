package com.atlasos.atlas_os_backend.infrastructure.service;

import com.atlasos.atlas_os_backend.infrastructure.repository.spec.CelularSpecification;

import com.atlasos.atlas_os_backend.api.dto.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.service.CelularQueryService;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.exception.CelularNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.CelularRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CelularQueryServiceImpl implements CelularQueryService {

    private final CelularRepository celularRepository;

    /**
     * {@inheritDoc}
     *
     * @throws CelularNaoEncontradoException quando o registro não for encontrado no repositório
     */
    @Override
    public Celular buscarOuFalhar(Long id) {
        return celularRepository.findById(id)
                .orElseThrow(() -> new CelularNaoEncontradoException(id));
    }

    @Override
    public List<Celular> buscarPorFabricante(String fabricante) {
        return celularRepository.findByFabricanteOrderByDataLancamentoAsc(fabricante);
    }

    @Override
    public List<Celular> listar() {
        return celularRepository.findAll();
    }

    @Override
    public Page<Celular> buscarPaginado(CelularFiltro filtro, Pageable pageable) {
        Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
        return celularRepository.findAll(specification, pageable);
    }
}
