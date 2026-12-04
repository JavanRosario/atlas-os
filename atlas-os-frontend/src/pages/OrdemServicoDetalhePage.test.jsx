import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AuthProvider } from '../contexts/AuthContext';
import { OrdemServicoDetalhePage } from './OrdemServicoDetalhePage';
import { temaCorporativo } from '../theme/temaCorporativo';
import { ordemServicoService } from '../services/ordemServicoService';

describe('OrdemServicoDetalhePage (FRONT-09)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve exibir detalhe, timeline, executar transicao de status e baixar PDF', async () => {
    const user = userEvent.setup();
    const osInicial = {
      id: 7,
      codigoPublico: '01950000-0000-7000-8000-000000000007',
      status: 'ABERTA',
      nomeCliente: 'Maria Silva',
      marcaAparelho: 'Apple',
      modeloAparelho: 'iPhone 15 Pro',
      relatoCliente: 'Não carrega',
      valorMaoDeObra: 0,
      valorPecas: 0,
      valorDesconto: 0,
      valorTotal: 0,
      historico: [{ id: 1, statusNovo: 'ABERTA', observacao: 'Ordem de serviço aberta.', ocorridoEm: '2026-12-04T12:00:00Z' }],
    };

    vi.spyOn(ordemServicoService, 'buscarDetalhe').mockResolvedValueOnce(osInicial);
    vi.spyOn(ordemServicoService, 'iniciarAnalise').mockResolvedValueOnce({
      ...osInicial,
      status: 'EM_ANALISE',
      historico: [
        ...osInicial.historico,
        { id: 2, statusNovo: 'EM_ANALISE', observacao: 'Análise técnica iniciada.', ocorridoEm: '2026-12-04T12:10:00Z' },
      ],
    });
    const pdfSpy = vi.spyOn(ordemServicoService, 'baixarPdf').mockResolvedValueOnce();

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/7']}>
          <AuthProvider
            usuarioInicial={{ id: 1, nome: 'Técnico', email: 'tec@atlasos.com', perfil: 'TECNICO', nomeEmpresa: 'Loja A' }}
          >
            <Routes>
              <Route path="/ordens-servico/:id" element={<OrdemServicoDetalhePage />} />
            </Routes>
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    expect(await screen.findByText('Ordem de Serviço #7')).toBeInTheDocument();
    expect(screen.getByText('Ordem de serviço aberta.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /iniciar análise/i }));
    expect(await screen.findByText('Análise técnica iniciada.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /pdf entrada/i }));
    await waitFor(() => {
      expect(pdfSpy).toHaveBeenCalledWith(7, 'ENTRADA');
    });
  });
});
