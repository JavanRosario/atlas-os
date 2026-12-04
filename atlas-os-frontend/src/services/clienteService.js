import { apiClient } from '../api/apiClient';

export const clienteService = {
  async listar({ termo = '', page = 0, size = 10 } = {}) {
    const params = { page, size };
    if (termo && termo.trim()) {
      params.termo = termo.trim();
    }
    const { data } = await apiClient.get('/api/v1/clientes', { params });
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

  async buscarPorId(clienteId) {
    const { data } = await apiClient.get(`/api/v1/clientes/${clienteId}`);
    return data;
  },

  async cadastrar(payload) {
    const { data } = await apiClient.post('/api/v1/clientes', payload);
    return data;
  },

  async atualizar(clienteId, payload) {
    const { data } = await apiClient.put(`/api/v1/clientes/${clienteId}`, payload);
    return data;
  },

  async buscarPerfil360(clienteId) {
    const { data } = await apiClient.get(`/api/v1/clientes/${clienteId}/perfil-360`);
    return data;
  },

  async atualizarAvaliacao(clienteId, payload) {
    const { data } = await apiClient.put(`/api/v1/clientes/${clienteId}/avaliacao`, payload);
    return data;
  },
};
