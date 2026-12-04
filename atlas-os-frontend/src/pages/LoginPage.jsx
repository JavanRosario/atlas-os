import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  CircularProgress,
  IconButton,
  InputAdornment,
  Snackbar,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import Visibility from '@mui/icons-material/Visibility';
import VisibilityOff from '@mui/icons-material/VisibilityOff';
import { extrairProblemaApi } from '../api/apiClient';
import { useAuth } from '../contexts/AuthContext';
import { TOKENS } from '../theme/temaCorporativo';

const PADRAO_EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

const PILARES_SISTEMA = [
  { codigo: '01', titulo: 'Isolamento por assistência', detalhe: 'Cada loja enxerga apenas seus clientes, aparelhos e ordens.' },
  { codigo: '02', titulo: 'Catálogo técnico integrado', detalhe: 'Vincule aparelhos ao catálogo de modelos ou cadastre manualmente.' },
  { codigo: '03', titulo: 'Controle de acesso por papel', detalhe: 'Permissões separadas para gerente, técnico e atendimento.' },
];

export function LoginPage() {
  const { estaAutenticado, carregando, entrar } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [mostrarSenha, setMostrarSenha] = useState(false);
  const [erroGeral, setErroGeral] = useState('');
  const [snackbarAberto, setSnackbarAberto] = useState(false);

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      email: '',
      senha: '',
    },
  });

  if (!carregando && estaAutenticado) {
    const destino = location.state?.from?.pathname || '/';
    return <Navigate to={destino} replace />;
  }

  const aoEnviar = async ({ email, senha }) => {
    setErroGeral('');
    setSnackbarAberto(false);
    try {
      await entrar(email.trim(), senha);
      const destino = location.state?.from?.pathname || '/';
      navigate(destino, { replace: true });
    } catch (error) {
      const problema = extrairProblemaApi(error);
      if (problema.campos) {
        Object.entries(problema.campos).forEach(([campo, mensagem]) => {
          if (campo === 'email' || campo === 'senha') {
            setError(campo, { type: 'server', message: String(mensagem) });
          }
        });
      }
      setErroGeral(problema.mensagem);
      setSnackbarAberto(true);
    }
  };

  return (
    <Box
      sx={{
        minHeight: '100dvh',
        display: 'grid',
        gridTemplateColumns: { xs: '1fr', md: '5fr 7fr' },
        bgcolor: TOKENS.bgSurface,
      }}
    >
      {/* Painel editorial técnico (esquerda) */}
      <Box
        component="aside"
        sx={{
          display: { xs: 'none', md: 'flex' },
          flexDirection: 'column',
          justifyContent: 'space-between',
          p: 6,
          bgcolor: TOKENS.bgCanvas,
          borderRight: `1px solid ${TOKENS.borderSubtle}`,
        }}
      >
        <Stack direction="row" spacing={1.5} alignItems="center">
          <Box
            aria-hidden="true"
            sx={{
              width: 28,
              height: 28,
              borderRadius: '6px',
              bgcolor: TOKENS.fgPrimary,
              color: '#FFFFFF',
              display: 'grid',
              placeItems: 'center',
              fontFamily: TOKENS.fontMono,
              fontSize: 13,
              fontWeight: 600,
            }}
          >
            A
          </Box>
          <Typography variant="subtitle1" fontWeight={700} letterSpacing="-0.02em">
            Atlas OS
          </Typography>
        </Stack>

        <Stack spacing={4} sx={{ maxWidth: 420 }}>
          <Stack spacing={1.5}>
            <Typography
              variant="h4"
              component="p"
              sx={{ fontSize: 'clamp(1.75rem, 2.2vw, 2.25rem)', color: TOKENS.fgPrimary }}
            >
              Bancada organizada, do balcão à entrega.
            </Typography>
            <Typography variant="body1" color="text.secondary">
              Centralize cadastro de clientes, histórico de aparelhos e emissão de ordens de serviço em um só fluxo.
            </Typography>
          </Stack>

          <Stack spacing={2.5} sx={{ pt: 2, borderTop: `1px solid ${TOKENS.borderSubtle}` }}>
            {PILARES_SISTEMA.map((item) => (
              <Stack key={item.codigo} direction="row" spacing={2} alignItems="flex-start">
                <Typography
                  className="dado-tecnico"
                  sx={{ color: TOKENS.accent, fontWeight: 600, pt: 0.25 }}
                >
                  {item.codigo}
                </Typography>
                <Box>
                  <Typography variant="body2" fontWeight={600} color="text.primary">
                    {item.titulo}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {item.detalhe}
                  </Typography>
                </Box>
              </Stack>
            ))}
          </Stack>
        </Stack>

        <Typography className="dado-tecnico" sx={{ color: TOKENS.fgMuted }}>
          ATLAS OS • GESTÃO DE ASSISTÊNCIA TÉCNICA
        </Typography>
      </Box>

      {/* Área de autenticação (direita) */}
      <Box
        component="main"
        sx={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          px: { xs: 3, sm: 6 },
          py: 6,
          bgcolor: TOKENS.bgSurface,
        }}
      >
        <Box sx={{ width: '100%', maxWidth: 400 }}>
          <Stack spacing={3.5}>
            <Stack spacing={1}>
              <Typography
                className="dado-tecnico"
                sx={{ color: TOKENS.accent, fontWeight: 600, textTransform: 'uppercase' }}
              >
                Atlas OS
              </Typography>
              <Typography variant="h5" component="h1" sx={{ fontSize: '1.625rem' }}>
                Entrar na sua conta
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Use seu e-mail corporativo e senha para acessar o painel da assistência.
              </Typography>
            </Stack>

            {erroGeral && (
              <Alert severity="error" onClose={() => setErroGeral('')}>
                {erroGeral}
              </Alert>
            )}

            <Box component="form" onSubmit={handleSubmit(aoEnviar)} noValidate>
              <Stack spacing={2.5}>
                <TextField
                  id="email"
                  label="E-mail"
                  type="email"
                  autoComplete="email"
                  autoFocus
                  fullWidth
                  error={Boolean(errors.email)}
                  helperText={errors.email?.message}
                  {...register('email', {
                    required: 'Informe o e-mail.',
                    pattern: {
                      value: PADRAO_EMAIL,
                      message: 'Informe um e-mail válido.',
                    },
                  })}
                />

                <TextField
                  id="senha"
                  label="Senha"
                  type={mostrarSenha ? 'text' : 'password'}
                  autoComplete="current-password"
                  fullWidth
                  error={Boolean(errors.senha)}
                  helperText={errors.senha?.message}
                  slotProps={{
                    input: {
                      endAdornment: (
                        <InputAdornment position="end">
                          <IconButton
                            aria-label={mostrarSenha ? 'Ocultar senha' : 'Mostrar senha'}
                            onClick={() => setMostrarSenha((prev) => !prev)}
                            edge="end"
                          >
                            {mostrarSenha ? <VisibilityOff /> : <Visibility />}
                          </IconButton>
                        </InputAdornment>
                      ),
                    },
                  }}
                  {...register('senha', {
                    required: 'Informe a senha.',
                  })}
                />

                <Button
                  type="submit"
                  variant="contained"
                  size="large"
                  fullWidth
                  disabled={isSubmitting}
                  sx={{ py: 1.35, mt: 0.5 }}
                >
                  {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Entrar'}
                </Button>
              </Stack>
            </Box>
          </Stack>
        </Box>
      </Box>

      <Snackbar
        open={snackbarAberto}
        autoHideDuration={5000}
        onClose={() => setSnackbarAberto(false)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity="error" variant="filled" onClose={() => setSnackbarAberto(false)}>
          {erroGeral}
        </Alert>
      </Snackbar>
    </Box>
  );
}
