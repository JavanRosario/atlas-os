import { useCallback, useEffect, useMemo, useState } from 'react';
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
  IconButton,
  InputAdornment,
  MenuItem,
  Paper,
  Skeleton,
  Snackbar,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import AddOutlined from '@mui/icons-material/AddOutlined';
import EditOutlined from '@mui/icons-material/EditOutlined';
import SearchOutlined from '@mui/icons-material/SearchOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { usuarioService } from '../services/usuarioService';

const PERFIS_DISPONIVEIS = [
  { valor: 'GERENTE', rotulo: 'Gerente', cor: 'primary' },
  { valor: 'TECNICO', rotulo: 'Técnico', cor: 'info' },
  { valor: 'ATENDENTE', rotulo: 'Atendente', cor: 'default' },
];

const COR_PERFIL = {
  SUPER_ADMIN: 'secondary',
  GERENTE: 'primary',
  TECNICO: 'info',
  ATENDENTE: 'default',
};

export function UsuariosPage() {
  const [usuarios, setUsuarios] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [busca, setBusca] = useState('');
  const [erroLista, setErroLista] = useState('');

  const [dialogAberto, setDialogAberto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [erroForm, setErroForm] = useState('');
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
      email: '',
      senha: '',
      perfil: 'TECNICO',
    },
  });

  const carregarUsuarios = useCallback(async () => {
    setCarregando(true);
    setErroLista('');
    try {
      const lista = await usuarioService.listar();
      setUsuarios(lista);
    } catch (error) {
      setErroLista(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregarUsuarios();
  }, [carregarUsuarios]);

  const usuariosFiltrados = useMemo(() => {
    const termo = busca.trim().toLowerCase();
    if (!termo) return usuarios;
    return usuarios.filter(
      (u) =>
        u.nome?.toLowerCase().includes(termo) ||
        u.email?.toLowerCase().includes(termo) ||
        u.perfil?.toLowerCase().includes(termo)
    );
  }, [usuarios, busca]);

  const abrirCriacao = () => {
    setEditando(null);
    setErroForm('');
    reset({ nome: '', email: '', senha: '', perfil: 'TECNICO' });
    setDialogAberto(true);
  };

  const abrirEdicao = (usuario) => {
    setEditando(usuario);
    setErroForm('');
    reset({ nome: usuario.nome, email: usuario.email, senha: '', perfil: usuario.perfil });
    setDialogAberto(true);
  };

  const aoSalvar = async (dados) => {
    setErroForm('');
    try {
      if (editando) {
        const atualizado = await usuarioService.atualizar(editando.id, {
          nome: dados.nome.trim(),
          email: dados.email.trim(),
          perfil: dados.perfil,
        });
        setUsuarios((prev) => prev.map((u) => (u.id === atualizado.id ? atualizado : u)));
        setSnackbar({ aberto: true, mensagem: 'Usuário atualizado com sucesso!', severidade: 'success' });
      } else {
        const criado = await usuarioService.cadastrar({
          nome: dados.nome.trim(),
          email: dados.email.trim(),
          senha: dados.senha,
          perfil: dados.perfil,
        });
        setUsuarios((prev) => [criado, ...prev]);
        setSnackbar({ aberto: true, mensagem: 'Usuário cadastrado com sucesso!', severidade: 'success' });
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
            Usuários da Empresa
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Gerencie gerentes, técnicos e atendentes da sua assistência
          </Typography>
        </Box>
        <Button variant="contained" startIcon={<AddOutlined />} onClick={abrirCriacao}>
          Novo Usuário
        </Button>
      </Stack>

      <TextField
        placeholder="Buscar por nome, e-mail ou perfil..."
        size="small"
        value={busca}
        onChange={(e) => setBusca(e.target.value)}
        sx={{ maxWidth: 380, bgcolor: 'background.paper' }}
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

      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Nome</TableCell>
              <TableCell>E-mail</TableCell>
              <TableCell>Perfil</TableCell>
              <TableCell align="right">Ações</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {carregando ? (
              [0, 1, 2].map((linha) => (
                <TableRow key={linha}>
                  <TableCell><Skeleton variant="text" width="60%" /></TableCell>
                  <TableCell><Skeleton variant="text" width="75%" /></TableCell>
                  <TableCell><Skeleton variant="rounded" width={82} height={24} /></TableCell>
                  <TableCell align="right"><Skeleton variant="circular" width={28} height={28} sx={{ ml: 'auto' }} /></TableCell>
                </TableRow>
              ))
            ) : usuariosFiltrados.length === 0 ? (
              <TableRow>
                <TableCell colSpan={4} align="center" sx={{ py: 4 }}>
                  <Typography variant="body2" color="text.secondary">
                    Nenhum usuário encontrado.
                  </Typography>
                </TableCell>
              </TableRow>
            ) : (
              usuariosFiltrados.map((u) => (
                <TableRow key={u.id} hover>
                  <TableCell sx={{ fontWeight: 500 }}>{u.nome}</TableCell>
                  <TableCell className="dado-tecnico">{u.email}</TableCell>
                  <TableCell>
                    <Chip
                      label={u.perfil}
                      size="small"
                      color={COR_PERFIL[u.perfil] || 'default'}
                      variant="outlined"
                      sx={{ fontFamily: 'var(--font-mono)', fontSize: '0.7rem' }}
                    />
                  </TableCell>
                  <TableCell align="right">
                    <IconButton aria-label={`Editar ${u.nome}`} size="small" onClick={() => abrirEdicao(u)}>
                      <EditOutlined fontSize="small" />
                    </IconButton>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={dialogAberto} onClose={() => setDialogAberto(false)} maxWidth="xs" fullWidth>
        <DialogTitle>{editando ? 'Editar Usuário' : 'Novo Usuário'}</DialogTitle>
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
                {...register('nome', { required: 'Informe o nome.' })}
              />

              <TextField
                label="E-mail"
                type="email"
                fullWidth
                error={Boolean(errors.email)}
                helperText={errors.email?.message}
                {...register('email', {
                  required: 'Informe o e-mail.',
                  pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Informe um e-mail válido.' },
                })}
              />

              {!editando && (
                <TextField
                  label="Senha inicial"
                  type="password"
                  fullWidth
                  error={Boolean(errors.senha)}
                  helperText={errors.senha?.message}
                  {...register('senha', {
                    required: 'Informe a senha inicial.',
                    minLength: { value: 8, message: 'A senha deve ter no mínimo 8 caracteres.' },
                  })}
                />
              )}

              <TextField
                select
                label="Perfil"
                fullWidth
                defaultValue={editando?.perfil || 'TECNICO'}
                error={Boolean(errors.perfil)}
                helperText={errors.perfil?.message}
                {...register('perfil', { required: 'Selecione o perfil.' })}
              >
                {PERFIS_DISPONIVEIS.map((p) => (
                  <MenuItem key={p.valor} value={p.valor}>
                    {p.rotulo}
                  </MenuItem>
                ))}
              </TextField>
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
