import { apiClient } from '../api/apiClient';

export const celularService = {
  async buscarCatalogo({ fabricante = '', page = 0, size = 20 } = {}) {
    const resposta = await this.listarPaginado({ fabricante, page, size });
    return resposta.content;
  },

  async listarPaginado({ fabricante = '', page = 0, size = 10 } = {}) {
    const params = { page, size };
    if (fabricante && fabricante.trim()) {
      params.fabricante = fabricante.trim();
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
