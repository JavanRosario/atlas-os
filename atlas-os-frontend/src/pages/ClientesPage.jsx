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
import SearchOutlined from '@mui/icons-material/SearchOutlined';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { ModalAparelhosCliente } from '../components/ModalAparelhosCliente';
import { clienteService } from '../services/clienteService';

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

  const [clienteAparelhos, setClienteAparelhos] = useState(null);
  const [snackbar, setSnackbar] = useState({ aberto: false, mensagem: '', severidade: 'success' });

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      nome: '',
      cpfCnpj: '',
      telefone: '',
      email: '',
      observacoes: '',
    },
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
    reset({ nome: '', cpfCnpj: '', telefone: '', email: '', observacoes: '' });
    setDialogAberto(true);
  };

  const abrirEdicao = (cliente) => {
    setEditando(cliente);
    setErroForm('');
    reset({
      nome: cliente.nome || '',
      cpfCnpj: cliente.cpfCnpj || '',
      telefone: cliente.telefone || '',
      email: cliente.email || '',
      observacoes: cliente.observacoes || '',
    });
    setDialogAberto(true);
  };

  const aoSalvar = async (dados) => {
    setErroForm('');
    const payload = {
      nome: dados.nome.trim(),
      cpfCnpj: dados.cpfCnpj?.trim() || null,
      telefone: dados.telefone.trim(),
      email: dados.email?.trim() || null,
      observacoes: dados.observacoes?.trim() || null,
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
          setError(campo, { type: 'server', message: String(mensagem) });
        });
      }
      setErroForm(problema.mensagem);
    }
  };

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2}>
        <Box>
          <Typography variant="h5" component="h1">
            Clientes e Aparelhos
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Gerencie os clientes da sua assistência e os dispositivos vinculados ao catálogo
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
                clientes.map((c) => (
                  <TableRow key={c.id} hover>
                    <TableCell sx={{ fontWeight: 500 }}>{c.nome}</TableCell>
                    <TableCell className="dado-tecnico">{c.cpfCnpj || '—'}</TableCell>
                    <TableCell className="dado-tecnico">{c.telefone}</TableCell>
                    <TableCell>{c.email || '—'}</TableCell>
                    <TableCell align="right">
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
                ))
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
            <Stack spacing={2.5} sx={{ mt: 1 }}>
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
