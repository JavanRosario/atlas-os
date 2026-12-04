import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Box,
  Button,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  IconButton,
  InputAdornment,
  Paper,
  Skeleton,
  Snackbar,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TextField,
  Tooltip,
  Typography,
} from '@mui/material';
import AddOutlined from '@mui/icons-material/AddOutlined';
import EditOutlined from '@mui/icons-material/EditOutlined';
import InsightsOutlined from '@mui/icons-material/InsightsOutlined';
import LocationOnOutlined from '@mui/icons-material/LocationOnOutlined';
import SearchOutlined from '@mui/icons-material/SearchOutlined';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import StarRounded from '@mui/icons-material/StarRounded';
import WhatsApp from '@mui/icons-material/WhatsApp';
import { extrairProblemaApi } from '../api/apiClient';
import { DrawerPerfilCliente360 } from '../components/DrawerPerfilCliente360';
import { ModalAparelhosCliente } from '../components/ModalAparelhosCliente';
import { clienteService } from '../services/clienteService';
import { formatarCep, viaCepService } from '../services/viaCepService';
import { montarUrlWhatsApp } from '../utils/whatsapp';

const VALORES_INICIAIS = {
  nome: '',
  cpfCnpj: '',
  telefone: '',
  email: '',
  observacoes: '',
  cep: '',
  logradouro: '',
  numero: '',
  complemento: '',
  bairro: '',
  cidade: '',
  uf: '',
};

export function ClientesPage() {
  const [clientes, setClientes] = useState([]);
  const [totalElementos, setTotalElementos] = useState(0);
  const [pagina, setPagina] = useState(0);
  const [tamanhoPagina, setTamanhoPagina] = useState(10);
  const [busca, setBusca] = useState('');
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState('');

  const [dialogAberto, setDialogAberto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [erroForm, setErroForm] = useState('');
  const [buscandoCep, setBuscandoCep] = useState(false);
  const [erroCep, setErroCep] = useState('');

  const [clienteAparelhos, setClienteAparelhos] = useState(null);
  const [clientePerfil360, setClientePerfil360] = useState(null);
  const [snackbar, setSnackbar] = useState({ aberto: false, mensagem: '', severidade: 'success' });

  const {
    register,
    handleSubmit,
    reset,
    setError,
    setValue,
    getValues,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: VALORES_INICIAIS,
  });

  const carregarClientes = useCallback(async (termoAtual, pageAtual, sizeAtual) => {
    setCarregando(true);
    setErroLista('');
    try {
      const resposta = await clienteService.listar({
        termo: termoAtual,
        page: pageAtual,
        size: sizeAtual,
      });
      setClientes(resposta.content);
      setTotalElementos(resposta.totalElements);
    } catch (error) {
      setErroLista(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregarClientes(busca, pagina, tamanhoPagina);
  }, [busca, pagina, tamanhoPagina, carregarClientes]);

  const abrirCriacao = () => {
    setEditando(null);
    setErroForm('');
    setErroCep('');
    reset(VALORES_INICIAIS);
    setDialogAberto(true);
  };

  const abrirEdicao = (cliente) => {
    setEditando(cliente);
    setErroForm('');
    setErroCep('');
    const end = cliente.endereco || {};
    reset({
      nome: cliente.nome || '',
      cpfCnpj: cliente.cpfCnpj || '',
      telefone: cliente.telefone || '',
      email: cliente.email || '',
      observacoes: cliente.observacoes || '',
      cep: end.cep ? formatarCep(end.cep) : '',
      logradouro: end.logradouro || '',
      numero: end.numero || '',
      complemento: end.complemento || '',
      bairro: end.bairro || '',
      cidade: end.cidade || '',
      uf: end.uf || '',
    });
    setDialogAberto(true);
  };

  const consultarCepNoFormulario = async (cepInformado) => {
    const cepTexto = cepInformado ?? getValues('cep');
    const digitos = String(cepTexto || '').replace(/\D/g, '');
    if (digitos.length !== 8) {
      return;
    }
    setBuscandoCep(true);
    setErroCep('');
    try {
      const resultado = await viaCepService.consultarCep(digitos);
      setValue('cep', resultado.cep, { shouldValidate: true });
      setValue('logradouro', resultado.logradouro, { shouldDirty: true });
      setValue('bairro', resultado.bairro, { shouldDirty: true });
      setValue('cidade', resultado.cidade, { shouldDirty: true });
      setValue('uf', resultado.uf, { shouldDirty: true });
      if (resultado.complemento && !getValues('complemento')) {
        setValue('complemento', resultado.complemento, { shouldDirty: true });
      }
    } catch (error) {
      setErroCep(error?.message || 'Não foi possível consultar o CEP.');
    } finally {
      setBuscandoCep(false);
    }
  };

  const montarEnderecoPayload = (dados) => {
    const endereco = {
      cep: dados.cep?.trim() || null,
      logradouro: dados.logradouro?.trim() || null,
      numero: dados.numero?.trim() || null,
      complemento: dados.complemento?.trim() || null,
      bairro: dados.bairro?.trim() || null,
      cidade: dados.cidade?.trim() || null,
      uf: dados.uf?.trim() ? dados.uf.trim().toUpperCase() : null,
    };
    const temAlgumCampo = Object.values(endereco).some((v) => v !== null);
    return temAlgumCampo ? endereco : null;
  };

  const aoSalvar = async (dados) => {
    setErroForm('');
    const payload = {
      nome: dados.nome.trim(),
      cpfCnpj: dados.cpfCnpj?.trim() || null,
      telefone: dados.telefone.trim(),
      email: dados.email?.trim() || null,
      observacoes: dados.observacoes?.trim() || null,
      endereco: montarEnderecoPayload(dados),
    };

    try {
      if (editando) {
        const atualizado = await clienteService.atualizar(editando.id, payload);
        setClientes((prev) => prev.map((c) => (c.id === atualizado.id ? atualizado : c)));
        setSnackbar({ aberto: true, mensagem: 'Cliente atualizado com sucesso!', severidade: 'success' });
      } else {
        const criado = await clienteService.cadastrar(payload);
        setClientes((prev) => [criado, ...prev]);
        setTotalElementos((prev) => prev + 1);
        setSnackbar({ aberto: true, mensagem: 'Cliente cadastrado com sucesso!', severidade: 'success' });
      }
      setDialogAberto(false);
    } catch (error) {
      const problema = extrairProblemaApi(error);
      if (problema.campos) {
        Object.entries(problema.campos).forEach(([campo, mensagem]) => {
          const nomeCampo = campo.startsWith('endereco.') ? campo.replace('endereco.', '') : campo;
          setError(nomeCampo, { type: 'server', message: String(mensagem) });
        });
      }
      setErroForm(problema.mensagem);
    }
  };

  const cepRegister = register('cep', {
    pattern: {
      value: /^$|^[0-9]{5}-?[0-9]{3}$/,
      message: 'Informe um CEP válido (00000-000).',
    },
  });

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2}>
        <Box>
          <Typography variant="h5" component="h1">
            Clientes
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Gerencie os clientes cadastrados na sua assistência técnica
          </Typography>
        </Box>
        <Button variant="contained" startIcon={<AddOutlined />} onClick={abrirCriacao}>
          Novo Cliente
        </Button>
      </Stack>

      <TextField
        placeholder="Buscar por nome, CPF/CNPJ ou telefone..."
        size="small"
        value={busca}
        onChange={(e) => {
          setBusca(e.target.value);
          setPagina(0);
        }}
        sx={{ maxWidth: 420, bgcolor: 'background.paper' }}
        slotProps={{
          input: {
            startAdornment: (
              <InputAdornment position="start">
                <SearchOutlined fontSize="small" color="action" />
              </InputAdornment>
            ),
          },
        }}
      />

      {erroLista && <Alert severity="error">{erroLista}</Alert>}

      <Paper variant="outlined">
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Nome</TableCell>
                <TableCell>CPF / CNPJ</TableCell>
                <TableCell>Telefone</TableCell>
                <TableCell>E-mail</TableCell>
                <TableCell align="right">Ações</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {carregando ? (
                [0, 1, 2, 3].map((linha) => (
                  <TableRow key={linha}>
                    <TableCell><Skeleton variant="text" width="65%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="70%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="65%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="75%" /></TableCell>
                    <TableCell align="right"><Skeleton variant="rounded" width={56} height={24} sx={{ ml: 'auto' }} /></TableCell>
                  </TableRow>
                ))
              ) : clientes.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={5} align="center" sx={{ py: 4 }}>
                    <Typography variant="body2" color="text.secondary">
                      Nenhum cliente encontrado.
                    </Typography>
                  </TableCell>
                </TableRow>
              ) : (
                clientes.map((c) => {
                  const urlWhatsApp = montarUrlWhatsApp(c.telefone);
                  return (
                  <TableRow key={c.id} hover>
                    <TableCell>
                      <Stack direction="row" spacing={0.75} alignItems="center">
                        <Typography variant="body2" fontWeight={500}>
                          {c.nome}
                        </Typography>
                        {c.avaliacaoGeral && (
                          <Stack direction="row" spacing={0.25} alignItems="center" sx={{ color: 'warning.main' }}>
                            <StarRounded sx={{ fontSize: 15 }} />
                            <Typography variant="caption" fontWeight={700}>
                              {c.avaliacaoGeral}
                            </Typography>
                          </Stack>
                        )}
                      </Stack>
                      {c.endereco?.cidade && (
                        <Typography variant="caption" color="text.secondary">
                          {c.endereco.cidade}{c.endereco.uf ? `/${c.endereco.uf}` : ''}
                        </Typography>
                      )}
                    </TableCell>
                    <TableCell className="dado-tecnico">{c.cpfCnpj || '—'}</TableCell>
                    <TableCell className="dado-tecnico">
                      <Stack direction="row" spacing={0.5} alignItems="center">
                        <span>{c.telefone}</span>
                        {urlWhatsApp && (
                          <Tooltip title={`Abrir WhatsApp de ${c.nome}`}>
                            <IconButton
                              component="a"
                              href={urlWhatsApp}
                              target="_blank"
                              rel="noopener noreferrer"
                              aria-label={`WhatsApp de ${c.nome}`}
                              size="small"
                              color="success"
                            >
                              <WhatsApp fontSize="inherit" />
                            </IconButton>
                          </Tooltip>
                        )}
                      </Stack>
                    </TableCell>
                    <TableCell>{c.email || '—'}</TableCell>
                    <TableCell align="right">
                      <Tooltip title="Perfil 360° e histórico de OS">
                        <IconButton
                          aria-label={`Perfil 360 de ${c.nome}`}
                          size="small"
                          color="info"
                          onClick={() => setClientePerfil360(c)}
                        >
                          <InsightsOutlined fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Gerenciar aparelhos">
                        <IconButton
                          aria-label={`Aparelhos de ${c.nome}`}
                          size="small"
                          color="primary"
                          onClick={() => setClienteAparelhos(c)}
                        >
                          <SmartphoneOutlined fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Editar cliente">
                        <IconButton
                          aria-label={`Editar ${c.nome}`}
                          size="small"
                          onClick={() => abrirEdicao(c)}
                        >
                          <EditOutlined fontSize="small" />
                        </IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                  );
                })
              )}
            </TableBody>
          </Table>
        </TableContainer>

        <TablePagination
          component="div"
          count={totalElementos}
          page={pagina}
          onPageChange={(_, novaPagina) => setPagina(novaPagina)}
          rowsPerPage={tamanhoPagina}
          onRowsPerPageChange={(e) => {
            setTamanhoPagina(parseInt(e.target.value, 10));
            setPagina(0);
          }}
          rowsPerPageOptions={[5, 10, 25]}
          labelRowsPerPage="Linhas por página:"
          labelDisplayedRows={({ from, to, count }) => `${from}–${to} de ${count !== -1 ? count : `mais de ${to}`}`}
        />
      </Paper>

      <Dialog open={dialogAberto} onClose={() => setDialogAberto(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{editando ? 'Editar Cliente' : 'Novo Cliente'}</DialogTitle>
        <form onSubmit={handleSubmit(aoSalvar)} noValidate>
          <DialogContent>
            <Stack spacing={2.25} sx={{ mt: 1 }}>
              {erroForm && (
                <Alert severity="error" onClose={() => setErroForm('')}>
                  {erroForm}
                </Alert>
              )}

              <TextField
                label="Nome"
                fullWidth
                error={Boolean(errors.nome)}
                helperText={errors.nome?.message}
                {...register('nome', { required: 'Informe o nome do cliente.' })}
              />

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="CPF / CNPJ"
                  fullWidth
                  error={Boolean(errors.cpfCnpj)}
                  helperText={errors.cpfCnpj?.message}
                  {...register('cpfCnpj')}
                />

                <TextField
                  label="Telefone"
                  fullWidth
                  error={Boolean(errors.telefone)}
                  helperText={errors.telefone?.message}
                  {...register('telefone', { required: 'Informe o telefone.' })}
                />
              </Stack>

              <TextField
                label="E-mail"
                type="email"
                fullWidth
                error={Boolean(errors.email)}
                helperText={errors.email?.message}
                {...register('email', {
                  pattern: {
                    value: /^$|^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                    message: 'Informe um e-mail válido.',
                  },
                })}
              />

              <Divider textAlign="left">
                <Stack direction="row" spacing={0.5} alignItems="center">
                  <LocationOnOutlined fontSize="small" color="action" />
                  <Typography variant="caption" color="text.secondary" fontWeight={700} sx={{ textTransform: 'uppercase' }}>
                    Endereço (opcional)
                  </Typography>
                </Stack>
              </Divider>

              {erroCep && (
                <Alert severity="warning" onClose={() => setErroCep('')}>
                  {erroCep}
                </Alert>
              )}

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="CEP"
                  placeholder="00000-000"
                  sx={{ width: { xs: '100%', sm: 200 } }}
                  error={Boolean(errors.cep)}
                  helperText={errors.cep?.message || 'Busca automática via ViaCEP'}
                  {...cepRegister}
                  onChange={(e) => {
                    const formatado = formatarCep(e.target.value);
                    setValue('cep', formatado, { shouldValidate: true });
                    if (erroCep) setErroCep('');
                    if (formatado.replace(/\D/g, '').length === 8) {
                      consultarCepNoFormulario(formatado);
                    }
                  }}
                  slotProps={{
                    htmlInput: { inputMode: 'numeric', maxLength: 9 },
                    input: {
                      endAdornment: (
                        <InputAdornment position="end">
                          <Tooltip title="Buscar CEP">
                            <span>
                              <IconButton
                                aria-label="Buscar CEP"
                                size="small"
                                edge="end"
                                disabled={buscandoCep}
                                onClick={() => consultarCepNoFormulario()}
                              >
                                {buscandoCep ? <CircularProgress size={16} /> : <SearchOutlined fontSize="small" />}
                              </IconButton>
                            </span>
                          </Tooltip>
                        </InputAdornment>
                      ),
                    },
                  }}
                />

                <TextField
                  label="Logradouro"
                  fullWidth
                  error={Boolean(errors.logradouro)}
                  helperText={errors.logradouro?.message}
                  {...register('logradouro')}
                />
              </Stack>

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="Número"
                  sx={{ width: { xs: '100%', sm: 140 } }}
                  error={Boolean(errors.numero)}
                  helperText={errors.numero?.message}
                  {...register('numero')}
                />

                <TextField
                  label="Complemento"
                  fullWidth
                  error={Boolean(errors.complemento)}
                  helperText={errors.complemento?.message}
                  {...register('complemento')}
                />
              </Stack>

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="Bairro"
                  fullWidth
                  error={Boolean(errors.bairro)}
                  helperText={errors.bairro?.message}
                  {...register('bairro')}
                />

                <TextField
                  label="Cidade"
                  fullWidth
                  error={Boolean(errors.cidade)}
                  helperText={errors.cidade?.message}
                  {...register('cidade')}
                />

                <TextField
                  label="UF"
                  placeholder="SP"
                  sx={{ width: { xs: '100%', sm: 90 } }}
                  error={Boolean(errors.uf)}
                  helperText={errors.uf?.message}
                  slotProps={{ htmlInput: { maxLength: 2, style: { textTransform: 'uppercase' } } }}
                  {...register('uf', {
                    pattern: {
                      value: /^$|^[A-Za-z]{2}$/,
                      message: 'UF inválida.',
                    },
                  })}
                />
              </Stack>

              <TextField
                label="Observações"
                fullWidth
                multiline
                minRows={2}
                error={Boolean(errors.observacoes)}
                helperText={errors.observacoes?.message}
                {...register('observacoes')}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setDialogAberto(false)} color="inherit">
              Cancelar
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Salvar'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      <ModalAparelhosCliente
        cliente={clienteAparelhos}
        aberto={Boolean(clienteAparelhos)}
        aoFechar={() => setClienteAparelhos(null)}
        aoNotificar={(mensagem) => setSnackbar({ aberto: true, mensagem, severidade: 'success' })}
      />

      <DrawerPerfilCliente360
        cliente={clientePerfil360}
        aberto={Boolean(clientePerfil360)}
        aoFechar={() => setClientePerfil360(null)}
        aoAtualizarCliente={(atualizado) => {
          setClientes((prev) => prev.map((c) => (c.id === atualizado.id ? atualizado : c)));
          setClientePerfil360(atualizado);
        }}
        aoNotificar={(mensagem) => setSnackbar({ aberto: true, mensagem, severidade: 'success' })}
      />

      <Snackbar
        open={snackbar.aberto}
        autoHideDuration={4000}
        onClose={() => setSnackbar((prev) => ({ ...prev, aberto: false }))}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert
          severity={snackbar.severidade}
          variant="filled"
          onClose={() => setSnackbar((prev) => ({ ...prev, aberto: false }))}
        >
          {snackbar.mensagem}
        </Alert>
      </Snackbar>
    </Stack>
  );
}
