import axios from 'axios';

export const CHAVE_ACCESS_TOKEN = 'atlas_os_access_token';
export const CHAVE_REFRESH_TOKEN = 'atlas_os_refresh_token';
export const CHAVE_EMPRESA_ATIVA = 'atlas_os_empresa_ativa_id';

const baseURL = import.meta.env.VITE_API_URL || 'http://localhost:8081';

export const apiClient = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json, application/problem+json',
  },
});

let aoExpirarSessao = null;
let renovacaoEmAndamento = null;

export function registrarCallbackExpiracaoSessao(callback) {
  aoExpirarSessao = callback;
}

export function configurarTokenBearer(accessToken) {
  if (accessToken) {
    apiClient.defaults.headers.common.Authorization = `Bearer ${accessToken}`;
  } else {
    delete apiClient.defaults.headers.common.Authorization;
  }
}

export function configurarEmpresaAtiva(empresaId) {
  if (empresaId) {
    sessionStorage.setItem(CHAVE_EMPRESA_ATIVA, String(empresaId));
    apiClient.defaults.headers.common['X-Empresa-Id'] = String(empresaId);
  } else {
    sessionStorage.removeItem(CHAVE_EMPRESA_ATIVA);
    delete apiClient.defaults.headers.common['X-Empresa-Id'];
  }
}

apiClient.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(CHAVE_ACCESS_TOKEN);
  if (token && !config.headers?.Authorization) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  const empresaAtiva = sessionStorage.getItem(CHAVE_EMPRESA_ATIVA);
  if (empresaAtiva && !config.headers?.['X-Empresa-Id']) {
    config.headers = config.headers || {};
    config.headers['X-Empresa-Id'] = empresaAtiva;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const configOriginal = error.config;
    const status = error.response?.status;
    const url = configOriginal?.url || '';
    const isRotaAuth = url.includes('/api/v1/auth/login') || url.includes('/api/v1/auth/refresh');

    if (status !== 401 || !configOriginal || configOriginal._retry || isRotaAuth) {
      return Promise.reject(error);
    }

    const refreshToken = sessionStorage.getItem(CHAVE_REFRESH_TOKEN);
    if (!refreshToken) {
      if (aoExpirarSessao) aoExpirarSessao();
      return Promise.reject(error);
    }

    configOriginal._retry = true;

    try {
      if (!renovacaoEmAndamento) {
        renovacaoEmAndamento = axios
          .post(`${baseURL}/api/v1/auth/refresh`, { refreshToken })
          .then((res) => {
            const { accessToken, refreshToken: novoRefresh } = res.data;
            sessionStorage.setItem(CHAVE_ACCESS_TOKEN, accessToken);
            sessionStorage.setItem(CHAVE_REFRESH_TOKEN, novoRefresh);
            configurarTokenBearer(accessToken);
            return accessToken;
          })
          .finally(() => {
            renovacaoEmAndamento = null;
          });
      }

      const novoAccessToken = await renovacaoEmAndamento;
      configOriginal.headers = configOriginal.headers || {};
      configOriginal.headers.Authorization = `Bearer ${novoAccessToken}`;
      return apiClient(configOriginal);
    } catch (refreshError) {
      sessionStorage.removeItem(CHAVE_ACCESS_TOKEN);
      sessionStorage.removeItem(CHAVE_REFRESH_TOKEN);
      configurarTokenBearer(null);
      if (aoExpirarSessao) aoExpirarSessao();
      return Promise.reject(refreshError);
    }
  }
);

export function extrairProblemaApi(error) {
  const data = error?.response?.data;
  if (data && typeof data === 'object') {
    return {
      status: data.status ?? error.response?.status ?? 500,
      titulo: data.title || 'Erro na requisição',
      mensagem: data.detail || data.title || 'Não foi possível concluir a operação.',
      campos: data.fields && typeof data.fields === 'object' ? data.fields : null,
    };
  }
  return {
    status: error?.response?.status ?? 0,
    titulo: 'Erro de comunicação',
    mensagem: 'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.',
    campos: null,
  };
}
