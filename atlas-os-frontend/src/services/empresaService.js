import { apiClient } from '../api/apiClient';

export const empresaService = {
  async listar({ page = 0, size = 10 } = {}) {
    const { data } = await apiClient.get('/api/v1/empresas', { params: { page, size } });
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

  async buscarPorId(empresaId) {
    const { data } = await apiClient.get(`/api/v1/empresas/${empresaId}`);
    return data;
  },

  async cadastrar(payload) {
    const { data } = await apiClient.post('/api/v1/empresas', payload);
    return data;
  },

  async atualizar(empresaId, payload) {
    const { data } = await apiClient.put(`/api/v1/empresas/${empresaId}`, payload);
    return data;
  },
};
