import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { CssBaseline, ThemeProvider } from '@mui/material';
import { AuthProvider } from './contexts/AuthContext';
import { LayoutPrincipal } from './layouts/LayoutPrincipal';
import { AcessoNegadoPage } from './pages/AcessoNegadoPage';
import { ClientesPage } from './pages/ClientesPage';
import { InicioPage } from './pages/InicioPage';
import { LoginPage } from './pages/LoginPage';
import { NaoEncontradaPage } from './pages/NaoEncontradaPage';
import { UsuariosPage } from './pages/UsuariosPage';
import { RotaProtegida } from './routes/RotaProtegida';
import { temaCorporativo } from './theme/temaCorporativo';

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        element={
          <RotaProtegida>
            <LayoutPrincipal />
          </RotaProtegida>
        }
      >
        <Route path="/" element={<InicioPage />} />
        <Route path="/clientes" element={<ClientesPage />} />
        <Route
          path="/usuarios"
          element={
            <RotaProtegida perfisPermitidos={['SUPER_ADMIN', 'GERENTE']}>
              <UsuariosPage />
            </RotaProtegida>
          }
        />
        <Route path="/acesso-negado" element={<AcessoNegadoPage />} />
        <Route path="*" element={<NaoEncontradaPage />} />
      </Route>
    </Routes>
  );
}

export default function App() {
  return (
    <ThemeProvider theme={temaCorporativo}>
      <CssBaseline />
      <BrowserRouter>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </BrowserRouter>
    </ThemeProvider>
  );
}
