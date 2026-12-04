import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import {
  apiClient,
  CHAVE_ACCESS_TOKEN,
  CHAVE_EMPRESA_ATIVA,
  CHAVE_REFRESH_TOKEN,
  configurarEmpresaAtiva,
  configurarTokenBearer,
  registrarCallbackExpiracaoSessao,
} from '../api/apiClient';

const AuthContext = createContext(null);

export function AuthProvider({ children, usuarioInicial = null }) {
  const [usuario, setUsuario] = useState(usuarioInicial);
  const [empresasDisponiveis, setEmpresasDisponiveis] = useState([]);
  const [empresaAtivaId, setEmpresaAtivaId] = useState(() => sessionStorage.getItem(CHAVE_EMPRESA_ATIVA) || '');
  const [carregando, setCarregando] = useState(() => {
    if (usuarioInicial) return false;
    return Boolean(sessionStorage.getItem(CHAVE_ACCESS_TOKEN));
  });

  const limparSessao = useCallback(() => {
    sessionStorage.removeItem(CHAVE_ACCESS_TOKEN);
    sessionStorage.removeItem(CHAVE_REFRESH_TOKEN);
    configurarEmpresaAtiva(null);
    configurarTokenBearer(null);
    setEmpresasDisponiveis([]);
    setEmpresaAtivaId('');
    setUsuario(null);
  }, []);

  const selecionarEmpresaAtiva = useCallback((id) => {
    const valor = id ? String(id) : '';
    setEmpresaAtivaId(valor);
    configurarEmpresaAtiva(valor || null);
  }, []);

  useEffect(() => {
    registrarCallbackExpiracaoSessao(limparSessao);
    return () => registrarCallbackExpiracaoSessao(null);
  }, [limparSessao]);

  useEffect(() => {
    if (usuarioInicial) return;
    const tokenSalvo = sessionStorage.getItem(CHAVE_ACCESS_TOKEN);
    if (!tokenSalvo) {
      setCarregando(false);
      return;
    }

    let ativo = true;
    configurarTokenBearer(tokenSalvo);
    apiClient
      .get('/api/v1/usuarios/me')
      .then((res) => {
        if (ativo) setUsuario(res.data);
      })
      .catch(() => {
        if (ativo) limparSessao();
      })
      .finally(() => {
        if (ativo) setCarregando(false);
      });

    return () => {
      ativo = false;
    };
  }, [usuarioInicial, limparSessao]);

  useEffect(() => {
    if (usuarioInicial || usuario?.perfil !== 'SUPER_ADMIN') {
      return;
    }

    let ativo = true;
    apiClient
      .get('/api/v1/empresas', { params: { size: 100 } })
      .then((res) => {
        if (!ativo) return;
        const lista = Array.isArray(res.data?.content) ? res.data.content : [];
        setEmpresasDisponiveis(lista);
        if (lista.length === 0) return;

        const salva = sessionStorage.getItem(CHAVE_EMPRESA_ATIVA);
        const existeSalva = salva && lista.some((e) => String(e.id) === String(salva));
        const escolhida = existeSalva ? String(salva) : String(lista[0].id);
        setEmpresaAtivaId(escolhida);
        configurarEmpresaAtiva(escolhida);
      })
      .catch(() => {
        // Silencioso caso não haja empresas cadastradas ainda
      });

    return () => {
      ativo = false;
    };
  }, [usuario?.perfil, usuarioInicial]);

  const entrar = useCallback(async (email, senha) => {
    const { data: tokens } = await apiClient.post('/api/v1/auth/login', { email, senha });

    sessionStorage.setItem(CHAVE_ACCESS_TOKEN, tokens.accessToken);
    if (tokens.refreshToken) {
      sessionStorage.setItem(CHAVE_REFRESH_TOKEN, tokens.refreshToken);
    }
    configurarTokenBearer(tokens.accessToken);

    const { data: perfil } = await apiClient.get('/api/v1/usuarios/me');
    setUsuario(perfil);
    return perfil;
  }, []);

  const sair = useCallback(() => {
    limparSessao();
  }, [limparSessao]);

  const temPerfil = useCallback(
    (...perfisPermitidos) => {
      if (!usuario?.perfil) return false;
      return perfisPermitidos.includes(usuario.perfil);
    },
    [usuario]
  );

  const valor = useMemo(
    () => ({
      usuario,
      estaAutenticado: Boolean(usuario),
      carregando,
      empresasDisponiveis,
      empresaAtivaId,
      selecionarEmpresaAtiva,
      entrar,
      sair,
      temPerfil,
    }),
    [usuario, carregando, empresasDisponiveis, empresaAtivaId, selecionarEmpresaAtiva, entrar, sair, temPerfil]
  );

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const contexto = useContext(AuthContext);
  if (!contexto) {
    throw new Error('useAuth deve ser utilizado dentro de um AuthProvider.');
  }
  return contexto;
}
