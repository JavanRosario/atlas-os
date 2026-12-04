import axios from 'axios';

const baseURL = import.meta.env.VITE_API_URL || 'http://localhost:8081';

const publicoClient = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json, application/problem+json',
  },
});

export const portalPublicoService = {
  async consultar(codigoPublico) {
    const codigo = encodeURIComponent(codigoPublico);
    const { data } = await publicoClient.get(`/api/v1/publico/ordens-servico/${codigo}`);
    return data;
  },

  async aprovarOrcamento(codigoPublico) {
    const codigo = encodeURIComponent(codigoPublico);
    const { data } = await publicoClient.post(`/api/v1/publico/ordens-servico/${codigo}/aprovar`);
    return data;
  },

  async reprovarOrcamento(codigoPublico, motivo) {
    const codigo = encodeURIComponent(codigoPublico);
    const motivoLimpo = typeof motivo === 'string' && motivo.trim() ? motivo.trim() : null;
    const { data } = await publicoClient.post(`/api/v1/publico/ordens-servico/${codigo}/reprovar`, {
      motivo: motivoLimpo,
    });
    return data;
  },
};
