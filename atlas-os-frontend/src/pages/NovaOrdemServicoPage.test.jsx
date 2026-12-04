import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AuthProvider } from '../contexts/AuthContext';
import { NovaOrdemServicoPage } from './NovaOrdemServicoPage';
import { temaCorporativo } from '../theme/temaCorporativo';
import { clienteService } from '../services/clienteService';
import { aparelhoService } from '../services/aparelhoService';
import { ordemServicoService } from '../services/ordemServicoService';

describe('NovaOrdemServicoPage (FRONT-07)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve concluir o Stepper de 3 etapas e emitir a OS com checklist de entrada', async () => {
    const user = userEvent.setup();
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [{ id: 10, nome: 'Maria Silva', telefone: '(11) 98888-1111', cpfCnpj: '12345678901' }],
      totalElements: 1,
      number: 0,
      size: 15,
    });
    vi.spyOn(aparelhoService, 'listarPorCliente').mockResolvedValueOnce([
      { id: 20, clienteId: 10, marca: 'Apple', modelo: 'iPhone 15 Pro', imei: '356938035643809', cor: 'Titânio' },
    ]);
    const emitirSpy = vi.spyOn(ordemServicoService, 'emitir').mockResolvedValueOnce({
      id: 99,
      status: 'ABERTA',
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/nova']}>
          <AuthProvider
            usuarioInicial={{ id: 2, nome: 'Ana', email: 'ana@atlasos.com', perfil: 'ATENDENTE', nomeEmpresa: 'Loja A' }}
          >
            <Routes>
              <Route path="/ordens-servico/nova" element={<NovaOrdemServicoPage />} />
              <Route path="/ordens-servico/:id" element={<div>Detalhe OS 99</div>} />
            </Routes>
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    await user.click(await screen.findByText('Maria Silva'));
    await user.click(screen.getByRole('button', { name: /próximo: aparelho/i }));

    await user.click(await screen.findByText('Apple iPhone 15 Pro'));
    await user.click(screen.getByRole('button', { name: /próximo: checklist/i }));

    await user.type(screen.getByLabelText(/relato do cliente/i), 'Tela trincada após queda');
    await user.click(screen.getByLabelText(/tela quebrada/i));
    await user.click(screen.getByRole('button', { name: /emitir ordem de serviço/i }));

    await waitFor(() => {
      expect(emitirSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          clienteId: 10,
          aparelhoId: 20,
          relatoCliente: 'Tela trincada após queda',
          checklistEntrada: expect.objectContaining({ liga: true, telaQuebrada: true }),
        })
      );
    });

    expect(await screen.findByText('Detalhe OS 99')).toBeInTheDocument();
  });
});
