package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.exception.CelularNaoEncontradoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CelularQueryService {

    /**
     * Busca um celular pelo identificador ou falha imediatamente caso não exista registro.
     *
     * @param id identificador único do celular
     * @return entidade encontrada (nunca nula)
     * @throws CelularNaoEncontradoException quando não existir celular com o {@code id} informado
     */
    Celular buscarOuFalhar(Long id);

    /**
     * Busca celulares por correspondência exata do fabricante, ordenados pela data de lançamento ascendente.
     *
     * @param fabricante nome exato do fabricante
     * @return lista ordenada por {@code dataLancamento} crescente (vazia se não houver registros)
     */
    List<Celular> buscarPorFabricante(String fabricante);

    List<Celular> listar();

    /**
     * Executa consulta paginada aplicando filtros dinâmicos sobre {@code fabricante}, ano mínimo e lançamentos recentes.
     *
     * @param filtro   critérios opcionais de pesquisa
     * @param pageable configuração de página, tamanho e ordenação
     * @return página de celulares correspondente ao filtro
     */
    Page<Celular> buscarPaginado(CelularFiltro filtro, Pageable pageable);

    /**
     * Lista as marcas (fabricantes) distintas cadastradas no catálogo global, em ordem alfabética.
     *
     * @return lista ordenada de fabricantes distintos
     */
    List<String> listarMarcas();
}
