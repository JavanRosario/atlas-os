import { Paper, Typography } from '@mui/material';
import { useAuth } from '../contexts/AuthContext';

export function InicioPage() {
  const { usuario } = useAuth();

  return (
    <Paper variant="outlined" sx={{ p: 4 }}>
      <Typography variant="h5" gutterBottom>
        Bem-vindo, {usuario?.nome}
      </Typography>
      <Typography variant="body2" color="text.secondary">
        Sessão autenticada com sucesso{usuario?.nomeEmpresa ? ` — ${usuario.nomeEmpresa}` : ''}.
      </Typography>
    </Paper>
  );
}
