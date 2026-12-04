import { apiClient } from '../api/apiClient';

export const aparelhoService = {
  async listarPorCliente(clienteId) {
    const { data } = await apiClient.get('/api/v1/aparelhos', {
      params: { clienteId },
    });
    return Array.isArray(data) ? data : data?.content || [];
  },

  async buscarPorId(aparelhoId) {
    const { data } = await apiClient.get(`/api/v1/aparelhos/${aparelhoId}`);
    return data;
  },

  async cadastrar(payload) {
    const { data } = await apiClient.post('/api/v1/aparelhos', payload);
    return data;
  },

  async atualizar(aparelhoId, payload) {
    const { data } = await apiClient.put(`/api/v1/aparelhos/${aparelhoId}`, payload);
    return data;
  },

  async validarImei(imei) {
    const { data } = await apiClient.get('/api/v1/aparelhos/validar-imei', {
      params: { imei },
    });
    return data;
  },
};
