import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material';
import { AppRoutes } from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { temaCorporativo } from '../theme/temaCorporativo';
import { clienteService } from '../services/clienteService';
import { aparelhoService } from '../services/aparelhoService';
import { celularService } from '../services/celularService';
import { viaCepService } from '../services/viaCepService';

function renderizarApp(rotaInicial = '/clientes', perfil = 'ATENDENTE') {
  return render(
    <ThemeProvider theme={temaCorporativo}>
      <MemoryRouter initialEntries={[rotaInicial]}>
        <AuthProvider
          usuarioInicial={{
            id: 2,
            nome: 'Ana Atendente',
            email: 'ana@atlasos.com',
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

describe('ClientesPage e ModalAparelhosCliente (CLI-03)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve cadastrar um novo cliente e exibi-lo na tabela com Snackbar de sucesso', async () => {
    const user = userEvent.setup();
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [],
      totalElements: 0,
      number: 0,
      size: 10,
    });
    vi.spyOn(clienteService, 'cadastrar').mockResolvedValueOnce({
      id: 10,
      nome: 'Maria Silva',
      cpfCnpj: '12345678901',
      telefone: '(11) 98888-1111',
      email: 'maria@cliente.com',
      observacoes: null,
    });

    renderizarApp('/clientes', 'ATENDENTE');

    expect(await screen.findByText('Nenhum cliente encontrado.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /novo cliente/i }));
    await user.type(screen.getByLabelText(/^nome/i), 'Maria Silva');
    await user.type(screen.getByLabelText(/cpf \/ cnpj/i), '123.456.789-01');
    await user.type(screen.getByLabelText(/telefone/i), '(11) 98888-1111');
    await user.type(screen.getByLabelText(/e-mail/i), 'maria@cliente.com');
    await user.click(screen.getByRole('button', { name: /^salvar$/i }));

    expect(await screen.findByText('Maria Silva')).toBeInTheDocument();
    expect(screen.getByText('Cliente cadastrado com sucesso!')).toBeInTheDocument();
  });

  it('deve abrir o modal de aparelhos e cadastrar aparelho usando autocomplete do catálogo de celulares', async () => {
    const user = userEvent.setup();
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [
        {
          id: 10,
          nome: 'Carlos Pereira',
          cpfCnpj: '98765432100',
          telefone: '(11) 97777-2222',
          email: 'carlos@cliente.com',
        },
      ],
      totalElements: 1,
      number: 0,
      size: 10,
    });
    vi.spyOn(aparelhoService, 'listarPorCliente').mockResolvedValueOnce([]);
    vi.spyOn(celularService, 'buscarCatalogo').mockResolvedValue([
      { id: 5, fabricante: 'Apple', modelo: 'iPhone 15 Pro' },
      { id: 6, fabricante: 'Samsung', modelo: 'Galaxy S24 Ultra' },
    ]);
    const cadastrarAparelhoSpy = vi.spyOn(aparelhoService, 'cadastrar').mockResolvedValueOnce({
      id: 77,
      clienteId: 10,
      nomeCliente: 'Carlos Pereira',
      celularId: 5,
      marca: 'Apple',
      modelo: 'iPhone 15 Pro',
      imei: '356938035643809',
      cor: 'Titânio',
    });

    renderizarApp('/clientes', 'TECNICO');

    expect(await screen.findByText('Carlos Pereira')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /aparelhos de carlos pereira/i }));
    expect(await screen.findByText('Nenhum aparelho vinculado a este cliente.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /novo aparelho/i }));

    const campoCatalogo = screen.getByLabelText(/buscar no catálogo de celulares/i);
    await user.click(campoCatalogo);

    const opcaoApple = await screen.findByText('Apple iPhone 15 Pro');
    await user.click(opcaoApple);

    await user.type(screen.getByLabelText(/imei/i), '356938035643809');
    await user.type(screen.getByLabelText(/cor/i), 'Titânio');
    await user.click(screen.getByRole('button', { name: /salvar aparelho/i }));

    await waitFor(() => {
      expect(cadastrarAparelhoSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          clienteId: 10,
          celularId: 5,
          marca: 'Apple',
          modelo: 'iPhone 15 Pro',
          imei: '356938035643809',
          cor: 'Titânio',
        })
      );
    });

    expect(await screen.findByText('Apple iPhone 15 Pro')).toBeInTheDocument();
    expect(screen.getAllByText('Catálogo').length).toBeGreaterThanOrEqual(1);
  });

  it('deve preencher endereco automaticamente ao digitar CEP via ViaCEP e enviar no cadastro (CLI-06)', async () => {
    const user = userEvent.setup();
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [],
      totalElements: 0,
      number: 0,
      size: 10,
    });
    vi.spyOn(viaCepService, 'consultarCep').mockResolvedValueOnce({
      cep: '01310-100',
      logradouro: 'Avenida Paulista',
      complemento: '',
      bairro: 'Bela Vista',
      cidade: 'São Paulo',
      uf: 'SP',
    });
    const cadastrarSpy = vi.spyOn(clienteService, 'cadastrar').mockResolvedValueOnce({
      id: 22,
      nome: 'Juliana Costa',
      telefone: '(11) 99999-1234',
      endereco: {
        cep: '01310100',
        logradouro: 'Avenida Paulista',
        numero: '1000',
        bairro: 'Bela Vista',
        cidade: 'São Paulo',
        uf: 'SP',
      },
    });

    renderizarApp('/clientes', 'ATENDENTE');
    expect(await screen.findByText('Nenhum cliente encontrado.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /novo cliente/i }));
    await user.type(screen.getByLabelText(/^nome/i), 'Juliana Costa');
    await user.type(screen.getByLabelText(/telefone/i), '(11) 99999-1234');
    await user.type(screen.getByLabelText(/^cep/i), '01310100');

    await waitFor(() => {
      expect(screen.getByLabelText(/logradouro/i)).toHaveValue('Avenida Paulista');
    });
    expect(screen.getByLabelText(/bairro/i)).toHaveValue('Bela Vista');
    expect(screen.getByLabelText(/cidade/i)).toHaveValue('São Paulo');
    expect(screen.getByLabelText(/^uf/i)).toHaveValue('SP');

    await user.type(screen.getByLabelText(/número/i), '1000');
    await user.click(screen.getByRole('button', { name: /^salvar$/i }));

    await waitFor(() => {
      expect(cadastrarSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          nome: 'Juliana Costa',
          endereco: expect.objectContaining({
            cep: '01310-100',
            logradouro: 'Avenida Paulista',
            numero: '1000',
            bairro: 'Bela Vista',
            cidade: 'São Paulo',
            uf: 'SP',
          }),
        })
      );
    });
    expect(await screen.findByText('São Paulo/SP')).toBeInTheDocument();
  });

  it('deve exibir botao WhatsApp direto, abrir Perfil 360 com historico de OS e salvar avaliacao interna (CLI-07)', async () => {
    const user = userEvent.setup();
    const clienteBase = {
      id: 30,
      nome: 'Marcos Oliveira',
      cpfCnpj: '11122233344',
      telefone: '(11) 98888-5555',
      email: 'marcos@cliente.com',
      avaliacaoGeral: 4,
      observacaoAvaliacao: 'Bom cliente',
    };
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [clienteBase],
      totalElements: 1,
      number: 0,
      size: 10,
    });
    vi.spyOn(clienteService, 'buscarPerfil360').mockResolvedValueOnce({
      cliente: clienteBase,
      totalAparelhosCadastrados: 2,
      totalOrdensServico: 3,
      totalReparosConcluidos: 2,
      valorTotalGasto: 750,
      ordensServico: [
        {
          id: 101,
          codigoPublico: 'uuid-101',
          status: 'ENTREGUE',
          descricaoAparelho: 'Apple iPhone 14',
          valorTotal: 450,
          criadoEm: '2026-12-01T14:00:00Z',
        },
      ],
    });
    const avaliarSpy = vi.spyOn(clienteService, 'atualizarAvaliacao').mockResolvedValueOnce({
      ...clienteBase,
      avaliacaoGeral: 5,
      observacaoAvaliacao: 'Cliente recorrente excelente',
    });

    renderizarApp('/clientes', 'ATENDENTE');

    expect(await screen.findByText('Marcos Oliveira')).toBeInTheDocument();
    const linkWhatsApp = screen.getByRole('link', { name: /whatsapp de marcos oliveira/i });
    expect(linkWhatsApp).toHaveAttribute('href', 'https://wa.me/5511988885555');

    await user.click(screen.getByRole('button', { name: /perfil 360 de marcos oliveira/i }));

    expect(await screen.findByText('OS #101')).toBeInTheDocument();
    expect(screen.getByText('Apple iPhone 14')).toBeInTheDocument();
    expect(screen.getByText('2 / 3')).toBeInTheDocument();

    const campoObs = screen.getByLabelText(/observação interna da assistência/i);
    await user.clear(campoObs);
    await user.type(campoObs, 'Cliente recorrente excelente');
    await user.click(screen.getByRole('button', { name: /salvar avaliação/i }));

    await waitFor(() => {
      expect(avaliarSpy).toHaveBeenCalledWith(30, {
        avaliacaoGeral: 4,
        observacaoAvaliacao: 'Cliente recorrente excelente',
      });
    });
    expect(await screen.findByText('Avaliação do cliente salva com sucesso!')).toBeInTheDocument();
  });

  it('deve validar IMEI por Luhn e exibir alerta visual quando IMEI constar como bloqueado (CLI-05)', async () => {
    const user = userEvent.setup();
    vi.spyOn(clienteService, 'listar').mockResolvedValueOnce({
      content: [
        {
          id: 40,
          nome: 'Lucas Mendes',
          telefone: '(11) 96666-1111',
        },
      ],
      totalElements: 1,
      number: 0,
      size: 10,
    });
    vi.spyOn(aparelhoService, 'listarPorCliente').mockResolvedValueOnce([]);
    vi.spyOn(celularService, 'buscarCatalogo').mockResolvedValue([]);
    const validarImeiSpy = vi.spyOn(aparelhoService, 'validarImei').mockResolvedValueOnce({
      imei: '356938035643809',
      luhnValido: true,
      situacao: 'BLOQUEADO',
      bloqueado: true,
      mensagem: 'ATENÇÃO: IMEI consta na lista de impedimento/bloqueio.',
      urlVerificacaoManual: 'https://www.consultaaparelhoimpedido.com.br/',
    });

    renderizarApp('/clientes', 'TECNICO');

    expect(await screen.findByText('Lucas Mendes')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /aparelhos de lucas mendes/i }));
    await user.click(await screen.findByRole('button', { name: /novo aparelho/i }));

    const campoImei = screen.getByLabelText(/^imei/i);
    await user.type(campoImei, '356938035643800');
    await user.click(screen.getByRole('button', { name: /verificar imei/i }));
    expect(await screen.findByText(/imei inválido pelo algoritmo de luhn/i)).toBeInTheDocument();
    expect(validarImeiSpy).not.toHaveBeenCalled();

    await user.clear(campoImei);
    await user.type(campoImei, '356938035643809');
    await user.click(screen.getByRole('button', { name: /verificar imei/i }));

    await waitFor(() => {
      expect(validarImeiSpy).toHaveBeenCalledWith('356938035643809');
    });
    expect(await screen.findByText(/consta na lista de impedimento\/bloqueio/i)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /anatel/i })).toHaveAttribute(
      'href',
      'https://www.consultaaparelhoimpedido.com.br/'
    );
  });
});
