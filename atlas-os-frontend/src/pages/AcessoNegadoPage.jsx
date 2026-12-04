import { Box, Button, Paper, Stack, Typography } from '@mui/material';
import BlockOutlined from '@mui/icons-material/BlockOutlined';
import { useNavigate } from 'react-router-dom';

export function AcessoNegadoPage() {
  const navigate = useNavigate();

  return (
    <Box sx={{ minHeight: '70vh', display: 'flex', alignItems: 'center', justifyContent: 'center', p: 2 }}>
      <Paper variant="outlined" sx={{ p: 5, maxWidth: 460, textAlign: 'center' }}>
        <Stack spacing={2} alignItems="center">
          <BlockOutlined color="error" sx={{ fontSize: 48 }} />
          <Typography variant="h5" component="h1">
            403 — Acesso Negado
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Você não possui permissão para acessar esta página com o seu perfil atual.
          </Typography>
          <Button variant="contained" onClick={() => navigate('/', { replace: true })}>
            Voltar ao início
          </Button>
        </Stack>
      </Paper>
    </Box>
  );
}
