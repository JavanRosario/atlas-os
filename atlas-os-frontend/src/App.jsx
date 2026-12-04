import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { CssBaseline, ThemeProvider } from '@mui/material';
import { AuthProvider } from './contexts/AuthContext';
import { LayoutPrincipal } from './layouts/LayoutPrincipal';
import { AcessoNegadoPage } from './pages/AcessoNegadoPage';
import { AcompanharOrdemServicoPage } from './pages/AcompanharOrdemServicoPage';
import { CelularesPage } from './pages/CelularesPage';
import { ClientesPage } from './pages/ClientesPage';
import { EmpresasPage } from './pages/EmpresasPage';
import { InicioPage } from './pages/InicioPage';
import { LoginPage } from './pages/LoginPage';
import { NaoEncontradaPage } from './pages/NaoEncontradaPage';
import { NovaOrdemServicoPage } from './pages/NovaOrdemServicoPage';
import { OrdemServicoDetalhePage } from './pages/OrdemServicoDetalhePage';
import { OrdensServicoPage } from './pages/OrdensServicoPage';
import { UsuariosPage } from './pages/UsuariosPage';
import { RotaProtegida } from './routes/RotaProtegida';
import { temaCorporativo } from './theme/temaCorporativo';

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/acompanhar/:codigo" element={<AcompanharOrdemServicoPage />} />
      <Route
        element={
          <RotaProtegida>
            <LayoutPrincipal />
          </RotaProtegida>
        }
      >
        <Route path="/" element={<InicioPage />} />
        <Route path="/ordens-servico" element={<OrdensServicoPage />} />
        <Route path="/ordens-servico/nova" element={<NovaOrdemServicoPage />} />
        <Route path="/ordens-servico/:id" element={<OrdemServicoDetalhePage />} />
        <Route path="/clientes" element={<ClientesPage />} />
        <Route path="/celulares" element={<CelularesPage />} />
        <Route
          path="/empresas"
          element={
            <RotaProtegida perfisPermitidos={['SUPER_ADMIN']}>
              <EmpresasPage />
            </RotaProtegida>
          }
        />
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
