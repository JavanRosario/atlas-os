package com.atlasos.atlas_os_backend.infrastructure.persistence.celular;

import com.atlasos.atlas_os_backend.application.celular.query.CelularFiltro;
import com.atlasos.atlas_os_backend.application.celular.query.CelularQueryService;
import com.atlasos.atlas_os_backend.domain.model.celular.Celular;
import com.atlasos.atlas_os_backend.domain.model.celular.CelularNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.celular.CelularRepository;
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
