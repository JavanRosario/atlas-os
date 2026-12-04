import { apiClient } from '../api/apiClient';

export const ordemServicoService = {
  async listar(filtros = {}, { page = 0, size = 10, sort = 'criadoEm,desc' } = {}) {
    const params = { page, size, sort };
    Object.entries(filtros).forEach(([chave, valor]) => {
      if (valor !== undefined && valor !== null && String(valor).trim() !== '') {
        params[chave] = valor;
      }
    });
    const { data } = await apiClient.get('/api/v1/ordens-servico', { params });
    return {
      content: data?.content || [],
      totalElements: data?.totalElements ?? 0,
      number: data?.number ?? page,
      size: data?.size ?? size,
    };
  },

  async buscarDetalhe(ordemServicoId) {
    const { data } = await apiClient.get(`/api/v1/ordens-servico/${ordemServicoId}`);
    return data;
  },

  async emitir(payload) {
    const { data } = await apiClient.post('/api/v1/ordens-servico', payload);
    return data;
  },

  async iniciarAnalise(ordemServicoId) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/analise`);
    return data;
  },

  async registrarOrcamento(ordemServicoId, payload) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/orcamento`, payload);
    return data;
  },

  async aprovar(ordemServicoId) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/aprovacao`);
    return data;
  },

  async iniciarReparo(ordemServicoId) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/reparo`);
    return data;
  },

  async concluir(ordemServicoId, garantiaDias) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/conclusao`, {
      garantiaDias,
    });
    return data;
  },

  async entregar(ordemServicoId) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/entrega`);
    return data;
  },

  async cancelar(ordemServicoId, motivo) {
    const { data } = await apiClient.put(`/api/v1/ordens-servico/${ordemServicoId}/cancelamento`, {
      motivo,
    });
    return data;
  },

  async obterPdfBlob(ordemServicoId, tipo = 'ENTRADA') {
    const { data } = await apiClient.get(`/api/v1/ordens-servico/${ordemServicoId}/pdf`, {
      params: { tipo },
      responseType: 'blob',
    });
    return data;
  },

  async baixarPdf(ordemServicoId, tipo = 'ENTRADA') {
    const blob = await this.obterPdfBlob(ordemServicoId, tipo);
    const url = window.URL.createObjectURL(new Blob([blob], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.download = `os-${ordemServicoId}-${String(tipo).toLowerCase()}.pdf`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};
