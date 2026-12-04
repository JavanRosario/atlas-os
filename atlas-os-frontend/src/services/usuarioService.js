import { apiClient } from '../api/apiClient';

export const usuarioService = {
  async listar(params = { page: 0, size: 50 }) {
    const { data } = await apiClient.get('/api/v1/usuarios', { params });
    return Array.isArray(data) ? data : data?.content || [];
  },

  async cadastrar(payload) {
    const { data } = await apiClient.post('/api/v1/usuarios', payload);
    return data;
  },

  async atualizar(usuarioId, payload) {
    const { data } = await apiClient.put(`/api/v1/usuarios/${usuarioId}`, payload);
    return data;
  },

  async alterarSenha(usuarioId, { senhaAtual, novaSenha }) {
    await apiClient.put(`/api/v1/usuarios/${usuarioId}/senha`, { senhaAtual, novaSenha });
  },
};
