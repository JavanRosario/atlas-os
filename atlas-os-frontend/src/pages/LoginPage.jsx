import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  IconButton,
  InputAdornment,
  Snackbar,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import LockOutlined from '@mui/icons-material/LockOutlined';
import Visibility from '@mui/icons-material/Visibility';
import VisibilityOff from '@mui/icons-material/VisibilityOff';
import { extrairProblemaApi } from '../api/apiClient';
import { useAuth } from '../contexts/AuthContext';

const PADRAO_EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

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
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        bgcolor: 'background.default',
        px: 2,
      }}
    >
      <Card sx={{ width: '100%', maxWidth: 420 }}>
        <CardContent sx={{ p: 4 }}>
          <Stack spacing={3}>
            <Stack spacing={1} alignItems="center" textAlign="center">
              <Box
                sx={{
                  width: 44,
                  height: 44,
                  borderRadius: 2,
                  bgcolor: 'primary.main',
                  color: 'common.white',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                }}
              >
                <LockOutlined fontSize="small" />
              </Box>
              <Typography variant="h5" component="h1">
                Atlas OS
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Acesse sua conta corporativa para gerenciar ordens de serviço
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
                  sx={{ py: 1.25 }}
                >
                  {isSubmitting ? <CircularProgress size={22} color="inherit" /> : 'Entrar'}
                </Button>
              </Stack>
            </Box>
          </Stack>
        </CardContent>
      </Card>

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
