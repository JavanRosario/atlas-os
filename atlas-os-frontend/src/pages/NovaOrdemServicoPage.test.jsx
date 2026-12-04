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
import { celularService } from '../services/celularService';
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

  it('deve exibir o formulário inline quando o cliente não possui aparelhos, cadastrar via catálogo e selecionar para avançar ao Passo 3', async () => {
    const user = userEvent.setup();
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [{ id: 15, nome: 'João Souza', telefone: '(11) 99999-0000', cpfCnpj: '98765432100' }],
      totalElements: 1,
      number: 0,
      size: 15,
    });
    vi.spyOn(aparelhoService, 'listarPorCliente').mockResolvedValueOnce([]);
    vi.spyOn(celularService, 'buscarCatalogo').mockResolvedValue([
      { id: 5, fabricante: 'Samsung', modelo: 'Galaxy S24 Ultra' },
    ]);
    const cadastrarAparelhoSpy = vi.spyOn(aparelhoService, 'cadastrar').mockResolvedValueOnce({
      id: 42,
      clienteId: 15,
      celularId: 5,
      marca: 'Samsung',
      modelo: 'Galaxy S24 Ultra',
      cor: 'Preto',
      imei: '356938035643809',
      numeroSerie: 'SN12345',
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/nova']}>
          <AuthProvider
            usuarioInicial={{ id: 2, nome: 'Ana', email: 'ana@atlasos.com', perfil: 'ATENDENTE', nomeEmpresa: 'Loja A' }}
          >
            <Routes>
              <Route path="/ordens-servico/nova" element={<NovaOrdemServicoPage />} />
              <Route path="/ordens-servico/:id" element={<div>Detalhe OS</div>} />
            </Routes>
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    await user.click(await screen.findByText('João Souza'));
    await user.click(screen.getByRole('button', { name: /próximo: aparelho/i }));

    expect(await screen.findByText(/cadastrar novo aparelho/i)).toBeInTheDocument();
    expect(
      screen.queryByText(/este cliente ainda não possui aparelhos cadastrados\. vincule um aparelho na tela de clientes\./i)
    ).not.toBeInTheDocument();

    const campoCatalogo = screen.getByLabelText(/buscar no catálogo de celulares/i);
    await user.click(campoCatalogo);
    await user.click(await screen.findByText('Samsung Galaxy S24 Ultra'));

    await user.type(screen.getByLabelText(/^cor/i), 'Preto');
    await user.type(screen.getByLabelText(/^imei/i), '356938035643809');
    await user.type(screen.getByLabelText(/número de série/i), 'SN12345');

    await user.click(screen.getByRole('button', { name: /salvar e selecionar/i }));

    await waitFor(() => {
      expect(cadastrarAparelhoSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          clienteId: 15,
          celularId: 5,
          marca: 'Samsung',
          modelo: 'Galaxy S24 Ultra',
          cor: 'Preto',
          imei: '356938035643809',
          numeroSerie: 'SN12345',
        })
      );
    });

    expect(await screen.findByText('Samsung Galaxy S24 Ultra')).toBeInTheDocument();
    const btnChecklist = screen.getByRole('button', { name: /próximo: checklist/i });
    expect(btnChecklist).toBeEnabled();

    await user.click(btnChecklist);
    expect(await screen.findByLabelText(/relato do cliente/i)).toBeInTheDocument();
  });
});
