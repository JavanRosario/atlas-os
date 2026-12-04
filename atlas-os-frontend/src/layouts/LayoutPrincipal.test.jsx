import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';

function renderizarComo(perfil, rotaInicial = '/') {
  return render(
    <ThemeProvider theme={temaCorporativo}>
      <MemoryRouter initialEntries={[rotaInicial]}>
        <AuthProvider
          usuarioInicial={{
            id: 1,
            nome: 'Usuario Teste',
            email: 'teste@atlasos.com',
            perfil,
            nomeEmpresa: 'Assistência Tech',
          }}
        >
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    </ThemeProvider>
  );
}

describe('LayoutPrincipal e RotaProtegida (FRONT-03)', () => {
  it('deve exibir apenas módulos permitidos para TECNICO ocultando Usuários, Empresas e Financeiro', () => {
    renderizarComo('TECNICO', '/');

    expect(screen.getByText('Ordens de Serviço')).toBeInTheDocument();
    expect(screen.getByText('Clientes')).toBeInTheDocument();
    expect(screen.getByText('Estoque')).toBeInTheDocument();
    expect(screen.queryByText('Usuários')).not.toBeInTheDocument();
    expect(screen.queryByText('Empresas')).not.toBeInTheDocument();
    expect(screen.queryByText('Financeiro')).not.toBeInTheDocument();
  });

  it('deve exibir tela 403 Acesso Negado quando ATENDENTE tentar acessar /usuarios diretamente', () => {
    renderizarComo('ATENDENTE', '/usuarios');

    expect(screen.getByText(/403 — acesso negado/i)).toBeInTheDocument();
  });

  it('deve exibir tela 404 Página não encontrada para rota inexistente', () => {
    renderizarComo('GERENTE', '/rota-que-nao-existe');

    expect(screen.getByText(/404 — página não encontrada/i)).toBeInTheDocument();
  });
});
