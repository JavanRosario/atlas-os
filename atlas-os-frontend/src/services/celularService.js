import { apiClient } from '../api/apiClient';

export const celularService = {
  async buscarCatalogo({ fabricante = '', lancamentosRecentes = false, anoLancamentoMinimo = null, page = 0, size = 20 } = {}) {
    const resposta = await this.listarPaginado({ fabricante, lancamentosRecentes, anoLancamentoMinimo, page, size });
    return resposta.content;
  },

  async listarMarcas() {
    const { data } = await apiClient.get('/api/v1/celulares/marcas');
    return Array.isArray(data) ? data : [];
  },

  async listarPaginado({ fabricante = '', lancamentosRecentes = false, anoLancamentoMinimo = null, page = 0, size = 10 } = {}) {
    const params = { page, size };
    if (fabricante && fabricante.trim()) {
      params.fabricante = fabricante.trim();
    }
    if (lancamentosRecentes) {
      params.lancamentosRecentes = true;
      params.sort = 'dataLancamento,desc';
    }
    if (anoLancamentoMinimo) {
      params.anoLancamentoMinimo = anoLancamentoMinimo;
    }
    const { data } = await apiClient.get('/api/v1/celulares/fabricante-paginado', { params });
    if (Array.isArray(data)) {
      return { content: data, totalElements: data.length, number: 0, size: data.length };
    }
    return {
      content: data?.content || [],
      totalElements: data?.totalElements ?? 0,
      number: data?.number ?? page,
      size: data?.size ?? size,
    };
  },
};
