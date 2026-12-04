import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AuthProvider } from '../contexts/AuthContext';
import { OrdemServicoDetalhePage } from './OrdemServicoDetalhePage';
import { temaCorporativo } from '../theme/temaCorporativo';
import { ordemServicoService } from '../services/ordemServicoService';
import { clienteService } from '../services/clienteService';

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

  it('deve aplicar mascara BRL, calcular total liquido e bloquear desconto maior que mao de obra no orcamento', async () => {
    const user = userEvent.setup();
    const osEmAnalise = {
      id: 12,
      codigoPublico: '01950000-0000-7000-8000-000000000012',
      status: 'EM_ANALISE',
      nomeCliente: 'Carlos Souza',
      marcaAparelho: 'Samsung',
      modeloAparelho: 'Galaxy S24',
      relatoCliente: 'Tela trincada',
      valorMaoDeObra: 0,
      valorPecas: 0,
      valorDesconto: 0,
      valorTotal: 0,
      historico: [{ id: 1, statusNovo: 'EM_ANALISE', observacao: 'Análise técnica iniciada.', ocorridoEm: '2026-12-04T12:10:00Z' }],
    };

    vi.spyOn(ordemServicoService, 'buscarDetalhe').mockResolvedValueOnce(osEmAnalise);
    const registrarSpy = vi.spyOn(ordemServicoService, 'registrarOrcamento').mockResolvedValueOnce({
      ...osEmAnalise,
      status: 'AGUARDANDO_APROVACAO',
      laudoTecnico: 'Troca do módulo frontal completo.',
      valorMaoDeObra: 280,
      valorDesconto: 30,
      valorTotal: 250,
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/12']}>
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

    expect(await screen.findByText('Ordem de Serviço #12')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /registrar orçamento/i }));

    const campoLaudo = await screen.findByLabelText(/laudo técnico/i);
    const campoMaoDeObra = screen.getByLabelText(/valor da mão de obra/i);
    const campoDesconto = screen.getByLabelText(/desconto/i);

    expect(campoMaoDeObra).toHaveAttribute('inputmode', 'numeric');
    expect(campoDesconto).toHaveAttribute('inputmode', 'numeric');
    expect(campoMaoDeObra).toHaveValue('R$ 0,00');
    expect(campoDesconto).toHaveValue('R$ 0,00');

    // Testa laudo apenas com espaços e mão de obra zerada
    await user.type(campoLaudo, '   ');
    await user.click(screen.getByRole('button', { name: /salvar orçamento/i }));
    expect(await screen.findByText('Informe o laudo técnico.')).toBeInTheDocument();
    expect(screen.getByText('Informe um valor da mão de obra maior que R$ 0,00.')).toBeInTheDocument();

    await user.clear(campoLaudo);
    await user.type(campoLaudo, 'Troca do módulo frontal completo.');

    // Digita R$ 280,00 (28000 centavos) na mão de obra
    await user.type(campoMaoDeObra, '28000');
    expect(campoMaoDeObra).toHaveValue('R$ 280,00');
    expect(screen.getByTestId('total-liquido-orcamento')).toHaveTextContent('R$ 280,00');

    // Digita desconto maior que mão de obra (R$ 300,00) e verifica bloqueio
    await user.type(campoDesconto, '30000');
    expect(campoDesconto).toHaveValue('R$ 300,00');

    await user.click(screen.getByRole('button', { name: /salvar orçamento/i }));
    expect(await screen.findByText('O desconto não pode ser maior que o valor da mão de obra.')).toBeInTheDocument();
    expect(registrarSpy).not.toHaveBeenCalled();

    // Corrige desconto para R$ 30,00 e verifica total líquido em tempo real (R$ 250,00)
    await user.clear(campoDesconto);
    expect(campoDesconto).toHaveValue('R$ 0,00');
    await user.type(campoDesconto, '3000');
    expect(campoDesconto).toHaveValue('R$ 30,00');
    expect(screen.getByTestId('total-liquido-orcamento')).toHaveTextContent('R$ 250,00');

    await user.click(screen.getByRole('button', { name: /salvar orçamento/i }));
    await waitFor(() => {
      expect(registrarSpy).toHaveBeenCalledWith(12, {
        laudoTecnico: 'Troca do módulo frontal completo.',
        valorMaoDeObra: 280,
        valorDesconto: 30,
      });
    });
  });

  it('deve manter modal aberto e exibir erro da API ao falhar envio do orcamento', async () => {
    const user = userEvent.setup();
    const osEmAnalise = {
      id: 15,
      codigoPublico: '01950000-0000-7000-8000-000000000015',
      status: 'EM_ANALISE',
      nomeCliente: 'Ana Lima',
      marcaAparelho: 'Dell',
      modeloAparelho: 'Inspiron 15',
      relatoCliente: 'Não liga',
      valorMaoDeObra: 0,
      valorPecas: 0,
      valorDesconto: 0,
      valorTotal: 0,
      historico: [],
    };

    vi.spyOn(ordemServicoService, 'buscarDetalhe').mockResolvedValueOnce(osEmAnalise);
    vi.spyOn(ordemServicoService, 'registrarOrcamento').mockRejectedValueOnce({
      response: {
        status: 400,
        data: {
          status: 400,
          title: 'Dados inválidos',
          detail: 'Corrija os campos informados.',
          fields: {
            valorMaoDeObra: 'Valor mínimo não atingido.',
          },
        },
      },
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/15']}>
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

    expect(await screen.findByText('Ordem de Serviço #15')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /registrar orçamento/i }));

    await user.type(await screen.findByLabelText(/laudo técnico/i), 'Placa mãe em curto.');
    await user.type(screen.getByLabelText(/valor da mão de obra/i), '10000');
    await user.click(screen.getByRole('button', { name: /salvar orçamento/i }));

    expect(await screen.findByText('Corrija os campos informados.')).toBeInTheDocument();
    expect(screen.getByText('Valor mínimo não atingido.')).toBeInTheDocument();
    expect(screen.getByRole('dialog')).toBeInTheDocument();
  });

  it('deve copiar link publico e abrir WhatsApp direto quando cliente ja possui telefone cadastrado', async () => {
    const user = userEvent.setup();
    const codigoPublico = '01950000-0000-7000-8000-000000000020';
    const writeTextMock = vi.fn().mockResolvedValueOnce();
    const openSpy = vi.spyOn(window, 'open').mockImplementation(() => null);
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText: writeTextMock },
      configurable: true,
    });

    vi.spyOn(ordemServicoService, 'buscarDetalhe').mockResolvedValueOnce({
      id: 20,
      codigoPublico,
      status: 'AGUARDANDO_APROVACAO',
      clienteId: 55,
      nomeCliente: 'Fernanda Costa',
      marcaAparelho: 'Motorola',
      modeloAparelho: 'Edge 40',
      relatoCliente: 'Bateria descarregando rápido',
      valorMaoDeObra: 200,
      valorPecas: 0,
      valorDesconto: 0,
      valorTotal: 200,
      historico: [],
    });
    vi.spyOn(clienteService, 'buscarPorId').mockResolvedValueOnce({
      id: 55,
      nome: 'Fernanda Costa',
      telefone: '(11) 98765-4321',
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/20']}>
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

    expect(await screen.findByText('Ordem de Serviço #20')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /link de acompanhamento/i }));
    await waitFor(() => {
      expect(writeTextMock).toHaveBeenCalledWith(`${window.location.origin}/acompanhar/${codigoPublico}`);
    });
    expect(await screen.findByText('Link de acompanhamento copiado!')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /enviar no whatsapp/i }));
    await waitFor(() => {
      expect(openSpy).toHaveBeenCalledTimes(1);
    });
    const urlAberta = openSpy.mock.calls[0][0];
    expect(urlAberta).toContain('https://wa.me/5511987654321?text=');
    expect(decodeURIComponent(urlAberta)).toContain(`/acompanhar/${codigoPublico}`);
  });

  it('deve abrir modal para cadastrar telefone quando cliente nao tem WhatsApp e disparar abertura apos salvar (PORTAL-04)', async () => {
    const user = userEvent.setup();
    const codigoPublico = '01950000-0000-7000-8000-000000000021';
    const openSpy = vi.spyOn(window, 'open').mockImplementation(() => null);

    vi.spyOn(ordemServicoService, 'buscarDetalhe').mockResolvedValueOnce({
      id: 21,
      codigoPublico,
      status: 'ABERTA',
      clienteId: 88,
      nomeCliente: 'Roberto Alves',
      marcaAparelho: 'Xiaomi',
      modeloAparelho: 'Redmi Note 13',
      relatoCliente: 'Conector USB frouxo',
      valorMaoDeObra: 0,
      valorPecas: 0,
      valorDesconto: 0,
      valorTotal: 0,
      historico: [],
    });
    vi.spyOn(clienteService, 'buscarPorId').mockResolvedValueOnce({
      id: 88,
      nome: 'Roberto Alves',
      cpfCnpj: '123.456.789-00',
      telefone: '',
      email: 'roberto@email.com',
      observacoes: 'Cliente VIP',
    });
    const atualizarSpy = vi.spyOn(clienteService, 'atualizar').mockResolvedValueOnce({
      id: 88,
      nome: 'Roberto Alves',
      telefone: '(21) 99988-7766',
    });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/21']}>
          <AuthProvider
            usuarioInicial={{ id: 1, nome: 'Atendente', email: 'atend@atlasos.com', perfil: 'ATENDENTE', nomeEmpresa: 'Loja A' }}
          >
            <Routes>
              <Route path="/ordens-servico/:id" element={<OrdemServicoDetalhePage />} />
            </Routes>
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    expect(await screen.findByText('Ordem de Serviço #21')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /enviar no whatsapp/i }));

    expect(await screen.findByText('Cadastrar Telefone do Cliente')).toBeInTheDocument();
    const campoTelefone = screen.getByLabelText(/whatsapp \/ telefone com ddd/i);

    await user.type(campoTelefone, '2199');
    await user.click(screen.getByRole('button', { name: /salvar e enviar/i }));
    expect(await screen.findByText(/informe um telefone válido com ddd/i)).toBeInTheDocument();
    expect(atualizarSpy).not.toHaveBeenCalled();

    await user.clear(campoTelefone);
    await user.type(campoTelefone, '21999887766');
    expect(campoTelefone).toHaveValue('(21) 99988-7766');

    await user.click(screen.getByRole('button', { name: /salvar e enviar/i }));

    await waitFor(() => {
      expect(atualizarSpy).toHaveBeenCalledWith(88, {
        nome: 'Roberto Alves',
        cpfCnpj: '123.456.789-00',
        telefone: '(21) 99988-7766',
        email: 'roberto@email.com',
        observacoes: 'Cliente VIP',
        endereco: null,
      });
    });

    await waitFor(() => {
      expect(openSpy).toHaveBeenCalledTimes(1);
    });
    expect(openSpy.mock.calls[0][0]).toContain('https://wa.me/5521999887766?text=');
    expect(decodeURIComponent(openSpy.mock.calls[0][0])).toContain(`/acompanhar/${codigoPublico}`);
  });

  it('deve atualizar status automaticamente sem F5 quando cliente aprovar orcamento e a aba receber foco (FRONT-21)', async () => {
    const osAguardando = {
      id: 30,
      codigoPublico: '01950000-0000-7000-8000-000000000030',
      status: 'AGUARDANDO_APROVACAO',
      nomeCliente: 'Beatriz Ramos',
      marcaAparelho: 'Apple',
      modeloAparelho: 'iPhone 13',
      relatoCliente: 'Troca de tela',
      valorMaoDeObra: 350,
      valorPecas: 0,
      valorDesconto: 0,
      valorTotal: 350,
      historico: [],
    };

    const buscarSpy = vi
      .spyOn(ordemServicoService, 'buscarDetalhe')
      .mockResolvedValueOnce(osAguardando)
      .mockResolvedValueOnce({
        ...osAguardando,
        status: 'APROVADA',
      });

    render(
      <ThemeProvider theme={temaCorporativo}>
        <MemoryRouter initialEntries={['/ordens-servico/30']}>
          <AuthProvider
            usuarioInicial={{ id: 1, nome: 'Atendente', email: 'atend@atlasos.com', perfil: 'ATENDENTE', nomeEmpresa: 'Loja A' }}
          >
            <Routes>
              <Route path="/ordens-servico/:id" element={<OrdemServicoDetalhePage />} />
            </Routes>
          </AuthProvider>
        </MemoryRouter>
      </ThemeProvider>
    );

    expect(await screen.findByText('Aguard. Aprovação')).toBeInTheDocument();

    window.dispatchEvent(new Event('focus'));

    await waitFor(() => {
      expect(buscarSpy).toHaveBeenCalledTimes(2);
    });
    expect(await screen.findByText('Aprovada')).toBeInTheDocument();
    expect(await screen.findByText(/orçamento aprovado pelo cliente! status atualizado automaticamente/i)).toBeInTheDocument();
  });
});
