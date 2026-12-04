import { Box, Button, Paper, Stack, Typography } from '@mui/material';
import SearchOffOutlined from '@mui/icons-material/SearchOffOutlined';
import { useNavigate } from 'react-router-dom';

export function NaoEncontradaPage() {
  const navigate = useNavigate();

  return (
    <Box sx={{ minHeight: '70vh', display: 'flex', alignItems: 'center', justifyContent: 'center', p: 2 }}>
      <Paper variant="outlined" sx={{ p: 5, maxWidth: 460, textAlign: 'center' }}>
        <Stack spacing={2} alignItems="center">
          <SearchOffOutlined color="action" sx={{ fontSize: 48 }} />
          <Typography variant="h5" component="h1">
            404 — Página não encontrada
          </Typography>
          <Typography variant="body2" color="text.secondary">
            O endereço solicitado não existe ou foi movido.
          </Typography>
          <Button variant="contained" onClick={() => navigate('/', { replace: true })}>
            Voltar ao início
          </Button>
        </Stack>
      </Paper>
    </Box>
  );
}
