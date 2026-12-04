import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';
import { usuarioService } from '../services/usuarioService';

function renderizarApp(rotaInicial = '/usuarios', perfil = 'GERENTE') {
  return render(
    <ThemeProvider theme={temaCorporativo}>
      <MemoryRouter initialEntries={[rotaInicial]}>
        <AuthProvider
          usuarioInicial={{
            id: 1,
            nome: 'Javan Gerente',
            email: 'javan@atlasos.com',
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

describe('UsuariosPage e ModalAlterarSenha (FRONT-04)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve permitir ao GERENTE criar um novo TECNICO e exibi-lo na tabela com Chip', async () => {
    const user = userEvent.setup();
    vi.spyOn(usuarioService, 'listar').mockResolvedValueOnce([]);
    vi.spyOn(usuarioService, 'cadastrar').mockResolvedValueOnce({
      id: 99,
      nome: 'Pedro Técnico',
      email: 'pedro@atlasos.com',
      perfil: 'TECNICO',
    });

    renderizarApp('/usuarios', 'GERENTE');

    expect(await screen.findByText('Nenhum usuário encontrado.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /novo usuário/i }));
    await user.type(screen.getByLabelText(/^nome/i), 'Pedro Técnico');
    await user.type(screen.getByLabelText(/e-mail/i), 'pedro@atlasos.com');
    await user.type(screen.getByLabelText(/senha inicial/i), 'SenhaForte123!');
    await user.click(screen.getByRole('button', { name: /^salvar$/i }));

    expect(await screen.findByText('Pedro Técnico')).toBeInTheDocument();
    expect(screen.getByText('TECNICO')).toBeInTheDocument();
  });

  it('deve permitir alterar a própria senha pelo menu do perfil exibindo Snackbar de sucesso', async () => {
    const user = userEvent.setup();
    vi.spyOn(usuarioService, 'alterarSenha').mockResolvedValueOnce();

    renderizarApp('/', 'TECNICO');

    await user.click(screen.getByRole('button', { name: /menu do usuário/i }));
    await user.click(screen.getByText('Alterar Senha'));

    await user.type(screen.getByLabelText(/senha atual/i), 'SenhaAtual123!');
    await user.type(screen.getByLabelText(/^nova senha/i), 'NovaSenhaForte9!');
    await user.type(screen.getByLabelText(/confirmar nova senha/i), 'NovaSenhaForte9!');
    await user.click(screen.getByRole('button', { name: /salvar senha/i }));

    await waitFor(() => {
      expect(screen.getByText('Senha alterada com sucesso!')).toBeInTheDocument();
    });
  });
});
