import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';
import { celularService } from '../services/celularService';

describe('CelularesPage (FRONT-06)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve listar modelos do catálogo global de celulares com especificações técnicas', async () => {
    vi.spyOn(celularService, 'listarPaginado').mockResolvedValueOnce({
      content: [
        {
          id: 1,
          fabricante: 'Apple',
          modelo: 'iPhone 15 Pro Max',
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
  });
});
