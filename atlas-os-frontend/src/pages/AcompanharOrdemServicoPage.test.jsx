import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AcompanharOrdemServicoPage } from './AcompanharOrdemServicoPage';
import { portalPublicoService } from '../services/portalPublicoService';
import { temaCorporativo } from '../theme/temaCorporativo';

const CODIGO_PUBLICO = '01950000-0000-7000-8000-000000000099';

function renderizarPaginaPublica(codigo = CODIGO_PUBLICO) {
  return render(
    <ThemeProvider theme={temaCorporativo}>
      <MemoryRouter initialEntries={[`/acompanhar/${codigo}`]}>
        <Routes>
          <Route path="/acompanhar/:codigo" element={<AcompanharOrdemServicoPage />} />
        </Routes>
      </MemoryRouter>
    </ThemeProvider>
  );
}

const osAguardandoAprovacaoMock = {
  codigoPublico: CODIGO_PUBLICO,
  nomeEmpresa: 'Atlas Tech Assistência',
  telefoneEmpresa: '(11) 98765-4321',
  primeiroNomeCliente: 'Maria',
  marcaAparelho: 'Apple',
  modeloAparelho: 'iPhone 15',
  corAparelho: 'Titânio Azul',
  status: 'AGUARDANDO_APROVACAO',
  descricaoStatus: 'Aguardando Aprovação',
  relatoCliente: 'Tela não dá imagem após queda.',
  laudoTecnico: 'Necessária substituição do display OLED original.',
  valorMaoDeObra: 850,
  valorPecas: 0,
  valorDesconto: 50,
  valorTotal: 800,
  garantiaDias: 90,
  garantiaAte: null,
  previstaEntregaEm: '2026-12-06T18:00:00Z',
  criadoEm: '2026-12-04T10:00:00Z',
  podeAprovarOuReprovar: true,
  historico: [
    {
      status: 'ABERTA',
      descricaoStatus: 'Aberta',
      observacao: 'Ordem de serviço aberta na recepção.',
      ocorridoEm: '2026-12-04T10:00:00Z',
    },
    {
      status: 'AGUARDANDO_APROVACAO',
      descricaoStatus: 'Orçamento Enviado',
      observacao: 'Orçamento registrado para avaliação do cliente.',
      ocorridoEm: '2026-12-04T14:30:00Z',
    },
  ],
};

describe('AcompanharOrdemServicoPage (FRONT-10)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve renderizar pagina publica sem autenticacao exibindo empresa, cliente, aparelho, orcamento e timeline', async () => {
    const consultarSpy = vi
      .spyOn(portalPublicoService, 'consultar')
      .mockResolvedValueOnce(osAguardandoAprovacaoMock);

    renderizarPaginaPublica();

    expect(await screen.findByText('Atlas Tech Assistência')).toBeInTheDocument();
    expect(consultarSpy).toHaveBeenCalledWith(CODIGO_PUBLICO);
    expect(screen.getByText('Olá, Maria')).toBeInTheDocument();
    expect(screen.getByText('Apple iPhone 15 — Titânio Azul')).toBeInTheDocument();
    expect(screen.getByText('Aguardando Aprovação')).toBeInTheDocument();
    expect(screen.getByText('Necessária substituição do display OLED original.')).toBeInTheDocument();
    expect(screen.getByText('R$ 850,00')).toBeInTheDocument();
    expect(screen.getByText('R$ 50,00')).toBeInTheDocument();
    expect(screen.getByTestId('valor-total-publico')).toHaveTextContent('R$ 800,00');
    expect(screen.getByText('Ordem de serviço aberta na recepção.')).toBeInTheDocument();
    expect(screen.getByText('Orçamento registrado para avaliação do cliente.')).toBeInTheDocument();

    const botaoWhatsApp = screen.getByRole('link', { name: /falar no whatsapp/i });
    expect(botaoWhatsApp).toHaveAttribute('href', expect.stringContaining('https://wa.me/5511987654321'));
  });

  it('deve aprovar orcamento quando podeAprovarOuReprovar for true e atualizar status para APROVADA', async () => {
    const user = userEvent.setup();
    vi.spyOn(portalPublicoService, 'consultar').mockResolvedValueOnce(osAguardandoAprovacaoMock);

    const osAprovada = {
      ...osAguardandoAprovacaoMock,
      status: 'APROVADA',
      descricaoStatus: 'Aprovada',
      podeAprovarOuReprovar: false,
      historico: [
        ...osAguardandoAprovacaoMock.historico,
        {
          status: 'APROVADA',
          descricaoStatus: 'Aprovada',
          observacao: 'Orçamento aprovado pelo cliente via portal público.',
          ocorridoEm: '2026-12-04T15:00:00Z',
        },
      ],
    };

    const aprovarSpy = vi.spyOn(portalPublicoService, 'aprovarOrcamento').mockResolvedValueOnce(osAprovada);

    renderizarPaginaPublica();

    const botaoAprovar = await screen.findByRole('button', { name: /aprovar orçamento/i });
    await user.click(botaoAprovar);

    await waitFor(() => {
      expect(aprovarSpy).toHaveBeenCalledWith(CODIGO_PUBLICO);
    });

    expect(await screen.findByText(/orçamento aprovado com sucesso/i)).toBeInTheDocument();
    expect(screen.getAllByText('Aprovada').length).toBeGreaterThanOrEqual(1);
    expect(screen.getByText('Orçamento aprovado pelo cliente via portal público.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /aprovar orçamento/i })).not.toBeInTheDocument();
  });

  it('deve reprovar orcamento informando motivo com contador e atualizar status para CANCELADA', async () => {
    const user = userEvent.setup();
    vi.spyOn(portalPublicoService, 'consultar').mockResolvedValueOnce(osAguardandoAprovacaoMock);

    const osCancelada = {
      ...osAguardandoAprovacaoMock,
      status: 'CANCELADA',
      descricaoStatus: 'Cancelada',
      podeAprovarOuReprovar: false,
      historico: [
        ...osAguardandoAprovacaoMock.historico,
        {
          status: 'CANCELADA',
          descricaoStatus: 'Cancelada',
          observacao: 'Orçamento reprovado pelo cliente: Valor acima do previsto.',
          ocorridoEm: '2026-12-04T15:10:00Z',
        },
      ],
    };

    const reprovarSpy = vi.spyOn(portalPublicoService, 'reprovarOrcamento').mockResolvedValueOnce(osCancelada);

    renderizarPaginaPublica();

    const botaoReprovar = await screen.findByRole('button', { name: /reprovar orçamento/i });
    await user.click(botaoReprovar);

    expect(await screen.findByRole('dialog')).toBeInTheDocument();
    expect(screen.getByText('0/450')).toBeInTheDocument();

    const campoMotivo = screen.getByLabelText(/motivo da reprovação/i);
    const motivo = 'Valor acima do previsto.';
    await user.type(campoMotivo, motivo);

    expect(screen.getByText(`${motivo.length}/450`)).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /confirmar reprovação/i }));

    await waitFor(() => {
      expect(reprovarSpy).toHaveBeenCalledWith(CODIGO_PUBLICO, motivo);
    });

    expect(
      await screen.findByText(/Orçamento reprovado\. A assistência técnica foi notificada\./i)
    ).toBeInTheDocument();
    expect(screen.getAllByText('Cancelada').length).toBeGreaterThanOrEqual(1);
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
  });

  it('deve exibir mensagem amigavel quando a OS retornar 404', async () => {
    vi.spyOn(portalPublicoService, 'consultar').mockRejectedValueOnce({
      response: {
        status: 404,
        data: {
          status: 404,
          title: 'Recurso não encontrado',
          detail: 'Ordem de serviço não encontrada.',
        },
      },
    });

    renderizarPaginaPublica('codigo-inexistente');

    expect(await screen.findByText('Ordem de Serviço não encontrada')).toBeInTheDocument();
    expect(screen.getByText(/o link pode estar incorreto, incompleto ou expirado/i)).toBeInTheDocument();
  });

  it('deve exibir erro de rede com botao tentar novamente e recarregar os dados ao clicar', async () => {
    const user = userEvent.setup();
    const consultarSpy = vi
      .spyOn(portalPublicoService, 'consultar')
      .mockRejectedValueOnce(new Error('Network Error'))
      .mockResolvedValueOnce(osAguardandoAprovacaoMock);

    renderizarPaginaPublica();

    expect(await screen.findByText(/não foi possível carregar o acompanhamento/i)).toBeInTheDocument();
    const botaoTentar = screen.getByRole('button', { name: /tentar novamente/i });

    await user.click(botaoTentar);

    expect(await screen.findByText('Atlas Tech Assistência')).toBeInTheDocument();
    expect(consultarSpy).toHaveBeenCalledTimes(2);
  });
});
