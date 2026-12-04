import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';
import { apiClient, CHAVE_ACCESS_TOKEN, CHAVE_REFRESH_TOKEN } from '../api/apiClient';

function renderizarApp({ rotaInicial = '/login', usuarioInicial = null } = {}) {
  return render(
    <ThemeProvider theme={temaCorporativo}>
      <MemoryRouter initialEntries={[rotaInicial]}>
        <AuthProvider usuarioInicial={usuarioInicial}>
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    </ThemeProvider>
  );
}

describe('LoginPage e fluxo de autenticação', () => {
  beforeEach(() => {
    sessionStorage.clear();
    delete apiClient.defaults.headers.common.Authorization;
    vi.restoreAllMocks();
  });

  afterEach(() => {
    sessionStorage.clear();
  });

  it('deve redirecionar visitante não autenticado para /login ao tentar acessar rota interna', () => {
    renderizarApp({ rotaInicial: '/' });

    expect(screen.getByRole('heading', { name: /atlas os/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /entrar/i })).toBeInTheDocument();
  });

  it('deve validar campos obrigatórios e formato de e-mail com React Hook Form', async () => {
    const user = userEvent.setup();
    const postSpy = vi.spyOn(apiClient, 'post');

    renderizarApp({ rotaInicial: '/login' });

    await user.click(screen.getByRole('button', { name: /entrar/i }));
    expect(await screen.findByText('Informe o e-mail.')).toBeInTheDocument();
    expect(screen.getByText('Informe a senha.')).toBeInTheDocument();
    expect(postSpy).not.toHaveBeenCalled();

    await user.type(screen.getByLabelText(/e-mail/i), 'email-invalido');
    await user.type(screen.getByLabelText(/^senha/i), '12345678');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    expect(await screen.findByText('Informe um e-mail válido.')).toBeInTheDocument();
    expect(postSpy).not.toHaveBeenCalled();
  });

  it('deve alternar visibilidade da senha ao clicar no botão mostrar/ocultar', async () => {
    const user = userEvent.setup();
    renderizarApp({ rotaInicial: '/login' });

    const campoSenha = screen.getByLabelText(/^senha/i);
    expect(campoSenha).toHaveAttribute('type', 'password');

    await user.click(screen.getByRole('button', { name: /mostrar senha/i }));
    expect(campoSenha).toHaveAttribute('type', 'text');

    await user.click(screen.getByRole('button', { name: /ocultar senha/i }));
    expect(campoSenha).toHaveAttribute('type', 'password');
  });

  it('deve autenticar com credenciais válidas, salvar sessão, anexar Bearer no Axios e navegar para início', async () => {
    const user = userEvent.setup();

    vi.spyOn(apiClient, 'post').mockResolvedValueOnce({
      data: {
        accessToken: 'jwt-access-valido',
        refreshToken: 'jwt-refresh-valido',
        tokenType: 'Bearer',
        expiresIn: 900,
      },
    });
    vi.spyOn(apiClient, 'get').mockResolvedValueOnce({
      data: {
        id: 1,
        nome: 'Javan Gerente',
        email: 'javan@atlasos.com',
        perfil: 'GERENTE',
        empresaId: 10,
        nomeEmpresa: 'Assistência Tech',
      },
    });

    renderizarApp({ rotaInicial: '/login' });

    await user.type(screen.getByLabelText(/e-mail/i), 'javan@atlasos.com');
    await user.type(screen.getByLabelText(/^senha/i), 'SenhaForte123!');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    expect(await screen.findByText(/bem-vindo, javan gerente/i)).toBeInTheDocument();
    expect(sessionStorage.getItem(CHAVE_ACCESS_TOKEN)).toBe('jwt-access-valido');
    expect(sessionStorage.getItem(CHAVE_REFRESH_TOKEN)).toBe('jwt-refresh-valido');
    expect(apiClient.defaults.headers.common.Authorization).toBe('Bearer jwt-access-valido');
  });

  it('deve exibir Alert claro para HTTP 401 RFC 9457 sem recarregar a página', async () => {
    const user = userEvent.setup();

    vi.spyOn(apiClient, 'post').mockRejectedValueOnce({
      response: {
        status: 401,
        data: {
          type: '/errors/credenciais-invalidas',
          title: 'Credenciais inválidas',
          status: 401,
          detail: 'Credenciais inválidas.',
        },
      },
    });

    renderizarApp({ rotaInicial: '/login' });

    await user.type(screen.getByLabelText(/e-mail/i), 'javan@atlasos.com');
    await user.type(screen.getByLabelText(/^senha/i), 'SenhaErrada!');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    await waitFor(() => {
      expect(screen.getAllByText('Credenciais inválidas.').length).toBeGreaterThanOrEqual(1);
    });
    expect(sessionStorage.getItem(CHAVE_ACCESS_TOKEN)).toBeNull();
  });

  it('deve redirecionar usuário já logado para fora de /login', () => {
    renderizarApp({
      rotaInicial: '/login',
      usuarioInicial: {
        id: 1,
        nome: 'Carlos Técnico',
        email: 'carlos@atlasos.com',
        perfil: 'TECNICO',
      },
    });

    expect(screen.getByText(/bem-vindo, carlos técnico/i)).toBeInTheDocument();
  });
});
