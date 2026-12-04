import { useState } from 'react';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  AppBar,
  Avatar,
  Box,
  Divider,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Menu,
  MenuItem,
  Stack,
  Toolbar,
  Typography,
} from '@mui/material';
import MenuOutlined from '@mui/icons-material/MenuOutlined';
import DashboardOutlined from '@mui/icons-material/DashboardOutlined';
import BuildOutlined from '@mui/icons-material/BuildOutlined';
import PeopleOutline from '@mui/icons-material/PeopleOutline';
import Inventory2Outlined from '@mui/icons-material/Inventory2Outlined';
import AttachMoneyOutlined from '@mui/icons-material/AttachMoneyOutlined';
import GroupOutlined from '@mui/icons-material/GroupOutlined';
import BusinessOutlined from '@mui/icons-material/BusinessOutlined';
import LockResetOutlined from '@mui/icons-material/LockResetOutlined';
import LogoutOutlined from '@mui/icons-material/LogoutOutlined';
import { useAuth } from '../contexts/AuthContext';
import { ModalAlterarSenha } from '../components/ModalAlterarSenha';

const LARGURA_DRAWER = 248;

const ITENS_MENU = [
  {
    titulo: 'Início',
    rota: '/',
    icone: DashboardOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
  },
  {
    titulo: 'Ordens de Serviço',
    rota: '/ordens-servico',
    icone: BuildOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
  },
  {
    titulo: 'Clientes',
    rota: '/clientes',
    icone: PeopleOutline,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
  },
  {
    titulo: 'Estoque',
    rota: '/estoque',
    icone: Inventory2Outlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
  },
  {
    titulo: 'Financeiro',
    rota: '/financeiro',
    icone: AttachMoneyOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE'],
  },
  {
    titulo: 'Usuários',
    rota: '/usuarios',
    icone: GroupOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE'],
  },
  {
    titulo: 'Empresas',
    rota: '/empresas',
    icone: BusinessOutlined,
    perfis: ['SUPER_ADMIN'],
  },
];

export function LayoutPrincipal() {
  const { usuario, sair, temPerfil } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [drawerAberto, setDrawerAberto] = useState(true);
  const [anchorMenu, setAnchorMenu] = useState(null);
  const [modalSenhaAberto, setModalSenhaAberto] = useState(false);

  const itensVisiveis = ITENS_MENU.filter((item) => temPerfil(...item.perfis));

  const inicial = usuario?.nome ? usuario.nome.charAt(0).toUpperCase() : 'U';

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar
        position="fixed"
        color="inherit"
        elevation={0}
        sx={{
          zIndex: (theme) => theme.zIndex.drawer + 1,
          borderBottom: '1px solid #E2E8F0',
          bgcolor: 'background.paper',
        }}
      >
        <Toolbar sx={{ justifyContent: 'space-between' }}>
          <Stack direction="row" spacing={1.5} alignItems="center">
            <IconButton
              aria-label="Alternar menu lateral"
              edge="start"
              onClick={() => setDrawerAberto((prev) => !prev)}
            >
              <MenuOutlined />
            </IconButton>
            <Typography variant="h6" fontWeight={700} color="primary">
              Atlas OS
            </Typography>
            {usuario?.nomeEmpresa && (
              <Typography variant="body2" color="text.secondary" sx={{ display: { xs: 'none', sm: 'block' } }}>
                • {usuario.nomeEmpresa}
              </Typography>
            )}
          </Stack>

          <Stack direction="row" spacing={1.5} alignItems="center">
            <Typography variant="body2" color="text.secondary" sx={{ display: { xs: 'none', md: 'block' } }}>
              {usuario?.nome}
            </Typography>
            <IconButton
              aria-label="Menu do usuário"
              onClick={(e) => setAnchorMenu(e.currentTarget)}
              size="small"
            >
              <Avatar sx={{ width: 34, height: 34, bgcolor: 'primary.main', fontSize: 14 }}>
                {inicial}
              </Avatar>
            </IconButton>
          </Stack>
        </Toolbar>
      </AppBar>

      <Menu
        anchorEl={anchorMenu}
        open={Boolean(anchorMenu)}
        onClose={() => setAnchorMenu(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
        transformOrigin={{ vertical: 'top', horizontal: 'right' }}
      >
        <Box sx={{ px: 2, py: 1 }}>
          <Typography variant="subtitle2">{usuario?.nome}</Typography>
          <Typography variant="caption" color="text.secondary">
            {usuario?.perfil}
          </Typography>
        </Box>
        <Divider />
        <MenuItem
          onClick={() => {
            setAnchorMenu(null);
            setModalSenhaAberto(true);
          }}
        >
          <ListItemIcon>
            <LockResetOutlined fontSize="small" />
          </ListItemIcon>
          Alterar Senha
        </MenuItem>
        <MenuItem
          onClick={() => {
            setAnchorMenu(null);
            sair();
          }}
        >
          <ListItemIcon>
            <LogoutOutlined fontSize="small" />
          </ListItemIcon>
          Sair
        </MenuItem>
      </Menu>

      <Drawer
        variant="persistent"
        open={drawerAberto}
        sx={{
          width: drawerAberto ? LARGURA_DRAWER : 0,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            width: LARGURA_DRAWER,
            boxSizing: 'border-box',
            borderRight: '1px solid #E2E8F0',
            bgcolor: 'background.paper',
          },
        }}
      >
        <Toolbar />
        <List sx={{ px: 1.5, py: 2 }}>
          {itensVisiveis.map((item) => {
            const Icone = item.icone;
            const ativo = location.pathname === item.rota;
            return (
              <ListItemButton
                key={item.rota}
                selected={ativo}
                onClick={() => navigate(item.rota)}
                sx={{ borderRadius: 2, mb: 0.5 }}
              >
                <ListItemIcon sx={{ minWidth: 38, color: ativo ? 'primary.main' : 'text.secondary' }}>
                  <Icone fontSize="small" />
                </ListItemIcon>
                <ListItemText
                  primary={item.titulo}
                  primaryTypographyProps={{ fontSize: 14, fontWeight: ativo ? 600 : 500 }}
                />
              </ListItemButton>
            );
          })}
        </List>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1, p: 3, minWidth: 0 }}>
        <Toolbar />
        <Outlet />
      </Box>

      <ModalAlterarSenha aberto={modalSenhaAberto} aoFechar={() => setModalSenhaAberto(false)} />
    </Box>
  );
}
