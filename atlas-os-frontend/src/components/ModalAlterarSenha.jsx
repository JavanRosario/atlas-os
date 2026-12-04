import { useState } from 'react';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Button,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Snackbar,
  Stack,
  TextField,
} from '@mui/material';
import { extrairProblemaApi } from '../api/apiClient';
import { useAuth } from '../contexts/AuthContext';
import { usuarioService } from '../services/usuarioService';

export function ModalAlterarSenha({ aberto, aoFechar }) {
  const { usuario } = useAuth();
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    reset,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      senhaAtual: '',
      novaSenha: '',
      confirmacaoNovaSenha: '',
    },
  });

  const novaSenha = watch('novaSenha');

  const handleFechar = () => {
    setErro('');
    reset();
    aoFechar();
  };

  const aoEnviar = async ({ senhaAtual, novaSenha: nova }) => {
    setErro('');
    try {
      await usuarioService.alterarSenha(usuario.id, { senhaAtual, novaSenha: nova });
      setSucesso(true);
      reset();
      aoFechar();
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    }
  };

  return (
    <>
      <Dialog open={aberto} onClose={handleFechar} maxWidth="xs" fullWidth>
        <DialogTitle>Alterar minha senha</DialogTitle>
        <form onSubmit={handleSubmit(aoEnviar)} noValidate>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              {erro && (
                <Alert severity="error" onClose={() => setErro('')}>
                  {erro}
                </Alert>
              )}

              <TextField
                label="Senha atual"
                type="password"
                fullWidth
                error={Boolean(errors.senhaAtual)}
                helperText={errors.senhaAtual?.message}
                {...register('senhaAtual', { required: 'Informe a senha atual.' })}
              />

              <TextField
                label="Nova senha"
                type="password"
                fullWidth
                error={Boolean(errors.novaSenha)}
                helperText={errors.novaSenha?.message}
                {...register('novaSenha', {
                  required: 'Informe a nova senha.',
                  minLength: { value: 8, message: 'A nova senha deve ter no mínimo 8 caracteres.' },
                  maxLength: { value: 72, message: 'A nova senha deve ter no máximo 72 caracteres.' },
                })}
              />

              <TextField
                label="Confirmar nova senha"
                type="password"
                fullWidth
                error={Boolean(errors.confirmacaoNovaSenha)}
                helperText={errors.confirmacaoNovaSenha?.message}
                {...register('confirmacaoNovaSenha', {
                  required: 'Confirme a nova senha.',
                  validate: (valor) => valor === novaSenha || 'As senhas não coincidem.',
                })}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={handleFechar} color="inherit">
              Cancelar
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Salvar senha'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      <Snackbar
        open={sucesso}
        autoHideDuration={4000}
        onClose={() => setSucesso(false)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity="success" variant="filled" onClose={() => setSucesso(false)}>
          Senha alterada com sucesso!
        </Alert>
      </Snackbar>
    </>
  );
}
