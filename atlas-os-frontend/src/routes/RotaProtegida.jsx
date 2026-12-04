import { Box, CircularProgress } from '@mui/material';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export function RotaProtegida({ children, perfisPermitidos }) {
  const { estaAutenticado, carregando, temPerfil } = useAuth();
  const location = useLocation();

  if (carregando) {
    return (
      <Box
        sx={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
        }}
      >
        <CircularProgress size={32} />
      </Box>
    );
  }

  if (!estaAutenticado) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (perfisPermitidos?.length > 0 && !temPerfil(...perfisPermitidos)) {
    return <Navigate to="/acesso-negado" replace />;
  }

  return children;
}
