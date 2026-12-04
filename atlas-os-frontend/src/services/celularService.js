import { apiClient } from '../api/apiClient';

export const celularService = {
  async buscarCatalogo({ fabricante = '', page = 0, size = 20 } = {}) {
    const params = { page, size };
    if (fabricante && fabricante.trim()) {
      params.fabricante = fabricante.trim();
    }
    const { data } = await apiClient.get('/api/v1/celulares/fabricante-paginado', { params });
    return Array.isArray(data) ? data : data?.content || [];
  },
};
