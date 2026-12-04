import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AuthProvider } from '../contexts/AuthContext';
import { OrdensServicoPage } from './OrdensServicoPage';
import { temaCorporativo } from '../theme/temaCorporativo';
import { ordemServicoService } from '../services/ordemServicoService';

describe('OrdensServicoPage (FRONT-08)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve listar ordens na fila e alternar para o Quadro Kanban por status', async () => {
    const user = userEvent.setup();
    vi.spyOn(ordemServicoService, 'listar').mockResolvedValue({
      content: [
        {
          id: 42,
          status: 'EM_REPARO',
          nomeCliente: 'Carlos Souza',
          descricaoAparelho: 'Samsung Galaxy S24 Ultra',
          valorTotal: 350.0,
          criadoEm: '2026-12-04T12:00:00Z',
        },
      ],
      totalElements: 1,
      number: 0,
      size: 10,
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter>
          <AuthProvider
            usuarioInicial={{ id: 1, nome: 'Técnico', email: 'tec@atlasos.com', perfil: 'TECNICO', nomeEmpresa: 'Loja A' }}
          >
            <OrdensServicoPage />
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    expect(await screen.findByText('Carlos Souza')).toBeInTheDocument();
    expect(screen.getByText('#42')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /visualizar os #42/i })).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /visualização em kanban/i }));
    expect(await screen.findByText('Em Reparo')).toBeInTheDocument();
    expect(screen.getByText('Samsung Galaxy S24 Ultra')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /visualizar os #42/i })).toBeInTheDocument();
  });
});
