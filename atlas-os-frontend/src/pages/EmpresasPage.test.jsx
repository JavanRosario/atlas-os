import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';
import { empresaService } from '../services/empresaService';

function renderizarComo(perfil = 'SUPER_ADMIN', rota = '/empresas') {
  return render(
    <ThemeProvider theme={temaCorporativo}>
      <MemoryRouter initialEntries={[rota]}>
        <AuthProvider
          usuarioInicial={{
            id: 1,
            nome: 'Admin SaaS',
            email: 'admin@atlasos.com',
            perfil,
            nomeEmpresa: perfil === 'SUPER_ADMIN' ? null : 'Empresa Admin Teste',
          }}
        >
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    </ThemeProvider>
  );
}

describe('EmpresasPage (FRONT-05)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve permitir ao SUPER_ADMIN cadastrar nova empresa com gerente inicial', async () => {
    const user = userEvent.setup();
    vi.spyOn(empresaService, 'listar').mockResolvedValueOnce({
      content: [],
      totalElements: 0,
      number: 0,
      size: 10,
    });
    const cadastrarSpy = vi.spyOn(empresaService, 'cadastrar').mockResolvedValueOnce({
      id: 2,
      nomeFantasia: 'Utech Reparos',
      cnpj: '22333444000199',
      telefone: '(11) 98888-7777',
      statusAssinatura: true,
      validade: '2027-01-01T23:59:59Z',
    });

    renderizarComo('SUPER_ADMIN', '/empresas');

    expect(await screen.findByText('Nenhuma empresa cadastrada.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /nova empresa/i }));
    await user.type(screen.getByLabelText(/nome fantasia/i), 'Utech Reparos');
    await user.type(screen.getByLabelText(/cnpj/i), '22333444000199');
    await user.type(screen.getByLabelText(/telefone/i), '(11) 98888-7777');
    await user.type(screen.getByLabelText(/nome do gerente/i), 'Carlos Dono');
    await user.type(screen.getByLabelText(/e-mail do gerente/i), 'carlos@utech.com');
    await user.type(screen.getByLabelText(/senha do gerente/i), 'SenhaForte123!');
    await user.click(screen.getByRole('button', { name: /salvar empresa/i }));

    await waitFor(() => {
      expect(cadastrarSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          nomeFantasia: 'Utech Reparos',
          cnpj: '22333444000199',
          gerenteInicial: expect.objectContaining({
            nome: 'Carlos Dono',
            email: 'carlos@utech.com',
          }),
        })
      );
    });

    expect(await screen.findByText('Utech Reparos')).toBeInTheDocument();
  });

  it('deve bloquear acesso de GERENTE em /empresas exibindo 403 Acesso Negado', () => {
    renderizarComo('GERENTE', '/empresas');
    expect(screen.getByText(/403 — acesso negado/i)).toBeInTheDocument();
  });
});
