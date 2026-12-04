import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';
import { celularService } from '../services/celularService';

describe('CelularesPage (FRONT-06 / CAT-01)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve listar modelos, carregar marcas dinamicas e filtrar por marca e lancamentos recentes', async () => {
    const user = userEvent.setup();
    vi.spyOn(celularService, 'listarMarcas').mockResolvedValueOnce(['Apple', 'Samsung', 'Xiaomi']);
    const listarSpy = vi.spyOn(celularService, 'listarPaginado').mockResolvedValue({
      content: [
        {
          id: 1,
          fabricante: 'Apple',
          modelo: 'iPhone 15 Pro Max',
          dataLancamento: '2023-09-22',
          memoriaRam: 8,
          armazenamento: 256,
          conectorDeCarga: 'USB Type-C 3.0',
          processador: 'Apple A17 Pro',
          tem5g: true,
        },
      ],
      totalElements: 1,
      number: 0,
      size: 10,
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/celulares']}>
          <AuthProvider
            usuarioInicial={{
              id: 2,
              nome: 'Técnico Teste',
              email: 'tecnico@atlasos.com',
              perfil: 'TECNICO',
              nomeEmpresa: 'Empresa Admin Teste',
            }}
          >
            <AppRoutes />
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    expect(await screen.findByText('iPhone 15 Pro Max')).toBeInTheDocument();
    expect(screen.getByText('Apple')).toBeInTheDocument();
    expect(screen.getByText('8GB / 256GB')).toBeInTheDocument();
    expect(screen.getAllByText('5G').length).toBeGreaterThanOrEqual(2);

    // Seleciona marca no Autocomplete
    const campoMarca = screen.getByLabelText(/marca \/ fabricante/i);
    await user.click(campoMarca);
    const opcaoSamsung = await screen.findByRole('option', { name: 'Samsung' });
    await user.click(opcaoSamsung);

    await waitFor(() => {
      expect(listarSpy).toHaveBeenCalledWith(
        expect.objectContaining({ fabricante: 'Samsung', lancamentosRecentes: false, page: 0 })
      );
    });

    // Ativa chip Lançamentos recentes
    await user.click(screen.getByRole('button', { name: /lançamentos recentes/i }));
    await waitFor(() => {
      expect(listarSpy).toHaveBeenCalledWith(
        expect.objectContaining({ fabricante: 'Samsung', lancamentosRecentes: true, page: 0 })
      );
    });
  });
});
