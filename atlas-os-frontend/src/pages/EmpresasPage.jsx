import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  FormControlLabel,
  IconButton,
  Paper,
  Skeleton,
  Snackbar,
  Stack,
  Switch,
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
import { extrairProblemaApi } from '../api/apiClient';
import { empresaService } from '../services/empresaService';

function formatarDataPtBr(iso) {
  if (!iso) return '—';
  const data = new Date(iso);
  if (Number.isNaN(data.getTime())) return '—';
  return new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short' }).format(data);
}

function paraInputData(iso) {
  if (!iso) {
    const padrao = new Date();
    padrao.setDate(padrao.getDate() + 30);
    return padrao.toISOString().slice(0, 10);
  }
  return new Date(iso).toISOString().slice(0, 10);
}

export function EmpresasPage() {
  const [empresas, setEmpresas] = useState([]);
  const [totalElementos, setTotalElementos] = useState(0);
  const [pagina, setPagina] = useState(0);
  const [tamanhoPagina, setTamanhoPagina] = useState(10);
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState('');

  const [dialogAberto, setDialogAberto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [erroForm, setErroForm] = useState('');
  const [statusAtivo, setStatusAtivo] = useState(true);
  const [snackbar, setSnackbar] = useState({ aberto: false, mensagem: '', severidade: 'success' });

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      nomeFantasia: '',
      cnpj: '',
      telefone: '',
      validade: paraInputData(),
      gerenteNome: '',
      gerenteEmail: '',
      gerenteSenha: '',
    },
  });

  const carregarEmpresas = useCallback(async (pageAtual, sizeAtual) => {
    setCarregando(true);
    setErroLista('');
    try {
      const resp = await empresaService.listar({ page: pageAtual, size: sizeAtual });
      setEmpresas(resp.content);
      setTotalElementos(resp.totalElements);
    } catch (error) {
      setErroLista(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregarEmpresas(pagina, tamanhoPagina);
  }, [pagina, tamanhoPagina, carregarEmpresas]);

  const abrirCriacao = () => {
    setEditando(null);
    setErroForm('');
    setStatusAtivo(true);
    reset({
      nomeFantasia: '',
      cnpj: '',
      telefone: '',
      validade: paraInputData(),
      gerenteNome: '',
      gerenteEmail: '',
      gerenteSenha: '',
    });
    setDialogAberto(true);
  };

  const abrirEdicao = (empresa) => {
    setEditando(empresa);
    setErroForm('');
    setStatusAtivo(Boolean(empresa.statusAssinatura));
    reset({
      nomeFantasia: empresa.nomeFantasia || '',
      cnpj: empresa.cnpj || '',
      telefone: empresa.telefone || '',
      validade: paraInputData(empresa.validade),
      gerenteNome: '',
      gerenteEmail: '',
      gerenteSenha: '',
    });
    setDialogAberto(true);
  };

  const aoSalvar = async (dados) => {
    setErroForm('');
    const validadeIso = new Date(`${dados.validade}T23:59:59Z`).toISOString();

    try {
      if (editando) {
        const atualizada = await empresaService.atualizar(editando.id, {
          nomeFantasia: dados.nomeFantasia.trim(),
          cnpj: dados.cnpj.trim(),
          telefone: dados.telefone?.trim() || null,
          logoUrl: editando.logoUrl || null,
          statusAssinatura: statusAtivo,
          validade: validadeIso,
        });
        setEmpresas((prev) => prev.map((e) => (e.id === atualizada.id ? atualizada : e)));
        setSnackbar({ aberto: true, mensagem: 'Empresa atualizada com sucesso!', severidade: 'success' });
      } else {
        const criada = await empresaService.cadastrar({
          nomeFantasia: dados.nomeFantasia.trim(),
          cnpj: dados.cnpj.trim(),
          telefone: dados.telefone?.trim() || null,
          logoUrl: null,
          statusAssinatura: statusAtivo,
          validade: validadeIso,
          gerenteInicial: {
            nome: dados.gerenteNome.trim(),
            email: dados.gerenteEmail.trim(),
            senha: dados.gerenteSenha,
          },
        });
        setEmpresas((prev) => [criada, ...prev]);
        setTotalElementos((prev) => prev + 1);
        setSnackbar({ aberto: true, mensagem: 'Empresa e gerente inicial cadastrados com sucesso!', severidade: 'success' });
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
            Empresas SaaS
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Gerencie as assistências técnicas cadastradas, assinaturas e onboarding de gerentes
          </Typography>
        </Box>
        <Button variant="contained" startIcon={<AddOutlined />} onClick={abrirCriacao}>
          Nova Empresa
        </Button>
      </Stack>

      {erroLista && <Alert severity="error">{erroLista}</Alert>}

      <Paper variant="outlined">
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Nome Fantasia</TableCell>
                <TableCell>CNPJ</TableCell>
                <TableCell>Telefone</TableCell>
                <TableCell>Validade</TableCell>
                <TableCell>Assinatura</TableCell>
                <TableCell align="right">Ações</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {carregando ? (
                [0, 1, 2].map((linha) => (
                  <TableRow key={linha}>
                    <TableCell><Skeleton variant="text" width="65%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="75%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="60%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="55%" /></TableCell>
                    <TableCell><Skeleton variant="rounded" width={68} height={22} /></TableCell>
                    <TableCell align="right"><Skeleton variant="circular" width={28} height={28} sx={{ ml: 'auto' }} /></TableCell>
                  </TableRow>
                ))
              ) : empresas.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} align="center" sx={{ py: 4 }}>
                    <Typography variant="body2" color="text.secondary">
                      Nenhuma empresa cadastrada.
                    </Typography>
                  </TableCell>
                </TableRow>
              ) : (
                empresas.map((e) => (
                  <TableRow key={e.id} hover>
                    <TableCell sx={{ fontWeight: 500 }}>{e.nomeFantasia}</TableCell>
                    <TableCell className="dado-tecnico">{e.cnpj || '—'}</TableCell>
                    <TableCell className="dado-tecnico">{e.telefone || '—'}</TableCell>
                    <TableCell className="dado-tecnico">{formatarDataPtBr(e.validade)}</TableCell>
                    <TableCell>
                      <Chip
                        label={e.statusAssinatura ? 'Ativa' : 'Inativa'}
                        size="small"
                        color={e.statusAssinatura ? 'success' : 'error'}
                        variant="outlined"
                      />
                    </TableCell>
                    <TableCell align="right">
                      <Tooltip title="Editar empresa">
                        <IconButton aria-label={`Editar ${e.nomeFantasia}`} size="small" onClick={() => abrirEdicao(e)}>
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
        <DialogTitle>{editando ? 'Editar Empresa' : 'Nova Empresa + Gerente Inicial'}</DialogTitle>
        <form onSubmit={handleSubmit(aoSalvar)} noValidate>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              {erroForm && (
                <Alert severity="error" onClose={() => setErroForm('')}>
                  {erroForm}
                </Alert>
              )}

              <TextField
                label="Nome Fantasia"
                fullWidth
                error={Boolean(errors.nomeFantasia)}
                helperText={errors.nomeFantasia?.message}
                {...register('nomeFantasia', { required: 'Informe o nome fantasia.' })}
              />

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="CNPJ"
                  fullWidth
                  error={Boolean(errors.cnpj)}
                  helperText={errors.cnpj?.message}
                  {...register('cnpj', { required: 'Informe o CNPJ.' })}
                />
                <TextField
                  label="Telefone"
                  fullWidth
                  error={Boolean(errors.telefone)}
                  helperText={errors.telefone?.message}
                  {...register('telefone')}
                />
              </Stack>

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} alignItems="center">
                <TextField
                  label="Validade da Assinatura"
                  type="date"
                  fullWidth
                  slotProps={{ inputLabel: { shrink: true } }}
                  error={Boolean(errors.validade)}
                  helperText={errors.validade?.message}
                  {...register('validade', { required: 'Informe a validade.' })}
                />
                <FormControlLabel
                  control={<Switch checked={statusAtivo} onChange={(e) => setStatusAtivo(e.target.checked)} />}
                  label="Assinatura ativa"
                  sx={{ minWidth: 165 }}
                />
              </Stack>

              {!editando && (
                <>
                  <Divider />
                  <Typography variant="subtitle2" fontWeight={600}>
                    Gerente Inicial da Assistência
                  </Typography>
                  <TextField
                    label="Nome do Gerente"
                    fullWidth
                    error={Boolean(errors.gerenteNome)}
                    helperText={errors.gerenteNome?.message}
                    {...register('gerenteNome', { required: 'Informe o nome do gerente.' })}
                  />
                  <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                    <TextField
                      label="E-mail do Gerente"
                      type="email"
                      fullWidth
                      error={Boolean(errors.gerenteEmail)}
                      helperText={errors.gerenteEmail?.message}
                      {...register('gerenteEmail', {
                        required: 'Informe o e-mail do gerente.',
                        pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Informe um e-mail válido.' },
                      })}
                    />
                    <TextField
                      label="Senha do Gerente"
                      type="password"
                      fullWidth
                      error={Boolean(errors.gerenteSenha)}
                      helperText={errors.gerenteSenha?.message}
                      {...register('gerenteSenha', {
                        required: 'Informe a senha inicial.',
                        minLength: { value: 8, message: 'Mínimo 8 caracteres.' },
                      })}
                    />
                  </Stack>
                </>
              )}
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setDialogAberto(false)} color="inherit">
              Cancelar
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Salvar Empresa'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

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
