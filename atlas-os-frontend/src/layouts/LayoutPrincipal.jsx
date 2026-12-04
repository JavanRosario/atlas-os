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
  Select,
  Stack,
  Toolbar,
  Typography,
} from '@mui/material';
import MenuOutlined from '@mui/icons-material/MenuOutlined';
import DashboardOutlined from '@mui/icons-material/DashboardOutlined';
import BuildOutlined from '@mui/icons-material/BuildOutlined';
import PeopleOutline from '@mui/icons-material/PeopleOutline';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import Inventory2Outlined from '@mui/icons-material/Inventory2Outlined';
import AttachMoneyOutlined from '@mui/icons-material/AttachMoneyOutlined';
import GroupOutlined from '@mui/icons-material/GroupOutlined';
import BusinessOutlined from '@mui/icons-material/BusinessOutlined';
import LockResetOutlined from '@mui/icons-material/LockResetOutlined';
import LogoutOutlined from '@mui/icons-material/LogoutOutlined';
import { useAuth } from '../contexts/AuthContext';
import { ModalAlterarSenha } from '../components/ModalAlterarSenha';
import { TOKENS } from '../theme/temaCorporativo';

const LARGURA_DRAWER = 244;

const ITENS_MENU = [
  {
    grupo: 'Operação',
    titulo: 'Início',
    rota: '/',
    icone: DashboardOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
    disponivel: true,
  },
  {
    grupo: 'Operação',
    titulo: 'Ordens de Serviço',
    rota: '/ordens-servico',
    icone: BuildOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
    disponivel: true,
  },
  {
    grupo: 'Operação',
    titulo: 'Clientes',
    rota: '/clientes',
    icone: PeopleOutline,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
    disponivel: true,
  },
  {
    grupo: 'Operação',
    titulo: 'Catálogo',
    rota: '/celulares',
    icone: SmartphoneOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
    disponivel: true,
  },
  {
    grupo: 'Operação',
    titulo: 'Estoque',
    rota: '/estoque',
    icone: Inventory2Outlined,
    perfis: ['SUPER_ADMIN', 'GERENTE', 'TECNICO', 'ATENDENTE'],
    disponivel: false,
  },
  {
    grupo: 'Administração',
    titulo: 'Financeiro',
    rota: '/financeiro',
    icone: AttachMoneyOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE'],
    disponivel: false,
  },
  {
    grupo: 'Administração',
    titulo: 'Usuários',
    rota: '/usuarios',
    icone: GroupOutlined,
    perfis: ['SUPER_ADMIN', 'GERENTE'],
    disponivel: true,
  },
  {
    grupo: 'Administração',
    titulo: 'Empresas',
    rota: '/empresas',
    icone: BusinessOutlined,
    perfis: ['SUPER_ADMIN'],
    disponivel: true,
  },
];

export function LayoutPrincipal() {
  const { usuario, sair, temPerfil, empresasDisponiveis, empresaAtivaId, selecionarEmpresaAtiva } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [drawerAberto, setDrawerAberto] = useState(true);
  const [anchorMenu, setAnchorMenu] = useState(null);
  const [modalSenhaAberto, setModalSenhaAberto] = useState(false);

  const itensVisiveis = ITENS_MENU.filter((item) => temPerfil(...item.perfis));
  const grupos = ['Operação', 'Administração']
    .map((nome) => ({
      nome,
      itens: itensVisiveis.filter((i) => i.grupo === nome),
    }))
    .filter((g) => g.itens.length > 0);

  const inicial = usuario?.nome ? usuario.nome.charAt(0).toUpperCase() : 'U';

  return (
    <Box sx={{ display: 'flex', minHeight: '100dvh', bgcolor: TOKENS.bgCanvas }}>
      <AppBar
        position="fixed"
        color="inherit"
        elevation={0}
        sx={{
          zIndex: (theme) => theme.zIndex.drawer + 1,
          borderBottom: `1px solid ${TOKENS.borderSubtle}`,
          bgcolor: TOKENS.bgSurface,
        }}
      >
        <Toolbar sx={{ minHeight: '56px !important', justifyContent: 'space-between', px: 2 }}>
          <Stack direction="row" spacing={1.5} alignItems="center">
            <IconButton
              aria-label="Alternar menu lateral"
              edge="start"
              size="small"
              onClick={() => setDrawerAberto((prev) => !prev)}
            >
              <MenuOutlined fontSize="small" />
            </IconButton>

            <Stack direction="row" spacing={1} alignItems="center">
              <Box
                aria-hidden="true"
                sx={{
                  width: 24,
                  height: 24,
                  borderRadius: '6px',
                  bgcolor: TOKENS.fgPrimary,
                  color: '#FFFFFF',
                  display: 'grid',
                  placeItems: 'center',
                  fontFamily: TOKENS.fontMono,
                  fontSize: 12,
                  fontWeight: 600,
                }}
              >
                A
              </Box>
              <Typography variant="subtitle1" fontWeight={700} color="text.primary" letterSpacing="-0.02em">
                Atlas OS
              </Typography>
            </Stack>

            {usuario?.perfil === 'SUPER_ADMIN' && empresasDisponiveis?.length > 0 ? (
              <Stack
                direction="row"
                spacing={1}
                alignItems="center"
                sx={{
                  pl: 1.5,
                  borderLeft: `1px solid ${TOKENS.borderSubtle}`,
                }}
              >
                <BusinessOutlined sx={{ fontSize: 16, color: TOKENS.fgMuted, display: { xs: 'none', sm: 'block' } }} />
                <Select
                  size="small"
                  value={empresaAtivaId || ''}
                  onChange={(e) => selecionarEmpresaAtiva(e.target.value)}
                  inputProps={{ 'aria-label': 'Empresa ativa para operação' }}
                  sx={{
                    minWidth: { xs: 140, sm: 200 },
                    height: 32,
                    fontSize: '0.8125rem',
                    fontWeight: 500,
                    bgcolor: TOKENS.bgCanvas,
                    '& .MuiSelect-select': { py: 0.5, px: 1.25 },
                  }}
                >
                  {empresasDisponiveis.map((emp) => (
                    <MenuItem key={emp.id} value={String(emp.id)} sx={{ fontSize: '0.85rem' }}>
                      {emp.nomeFantasia}
                    </MenuItem>
                  ))}
                </Select>
              </Stack>
            ) : (
              usuario?.nomeEmpresa && (
                <Typography
                  variant="body2"
                  color="text.secondary"
                  sx={{
                    display: { xs: 'none', sm: 'block' },
                    pl: 1.5,
                    borderLeft: `1px solid ${TOKENS.borderSubtle}`,
                  }}
                >
                  {usuario.nomeEmpresa}
                </Typography>
              )
            )}
          </Stack>

          <Stack direction="row" spacing={1.5} alignItems="center">
            <Box sx={{ display: { xs: 'none', md: 'block' }, textAlign: 'right' }}>
              <Typography variant="body2" fontWeight={600} lineHeight={1.2}>
                {usuario?.nome}
              </Typography>
              <Typography className="dado-tecnico" sx={{ fontSize: '0.7rem', color: TOKENS.fgMuted }}>
                {usuario?.perfil}
              </Typography>
            </Box>
            <IconButton
              aria-label="Menu do usuário"
              onClick={(e) => setAnchorMenu(e.currentTarget)}
              size="small"
            >
              <Avatar
                sx={{
                  width: 32,
                  height: 32,
                  bgcolor: TOKENS.fgPrimary,
                  color: '#FFFFFF',
                  fontSize: 13,
                  fontWeight: 600,
                }}
              >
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
        slotProps={{
          paper: {
            sx: {
              mt: 1,
              minWidth: 210,
              border: `1px solid ${TOKENS.borderSubtle}`,
              boxShadow: '0 8px 24px rgba(24, 24, 27, 0.08)',
            },
          },
        }}
      >
        <Box sx={{ px: 2, py: 1.25 }}>
          <Typography variant="subtitle2" fontWeight={600}>
            {usuario?.nome}
          </Typography>
          <Typography className="dado-tecnico" sx={{ fontSize: '0.72rem', color: TOKENS.fgMuted }}>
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
            borderRight: `1px solid ${TOKENS.borderSubtle}`,
            bgcolor: TOKENS.bgSurface,
          },
        }}
      >
        <Toolbar sx={{ minHeight: '56px !important' }} />
        <Box component="nav" aria-label="Navegação principal" sx={{ px: 1.5, py: 2 }}>
          <Stack spacing={2.5}>
            {grupos.map((grupo) => (
              <Box key={grupo.nome}>
                <Typography
                  sx={{
                    px: 1.5,
                    pb: 0.75,
                    fontSize: '0.6875rem',
                    fontWeight: 600,
                    letterSpacing: '0.06em',
                    textTransform: 'uppercase',
                    color: TOKENS.fgMuted,
                  }}
                >
                  {grupo.nome}
                </Typography>
                <List disablePadding>
                  {grupo.itens.map((item) => {
                    const Icone = item.icone;
                    const ativo = location.pathname === item.rota;
                    return (
                      <ListItemButton
                        key={item.rota}
                        selected={ativo}
                        onClick={() => navigate(item.rota)}
                        sx={{
                          position: 'relative',
                          borderRadius: '8px',
                          py: 0.85,
                          px: 1.5,
                          mb: 0.25,
                          color: ativo ? TOKENS.fgPrimary : TOKENS.fgSecondary,
                          bgcolor: ativo ? `${TOKENS.bgSubtle} !important` : 'transparent',
                          '&:hover': {
                            bgcolor: TOKENS.bgSubtle,
                          },
                          '&::before': ativo
                            ? {
                                content: '""',
                                position: 'absolute',
                                left: 0,
                                top: '20%',
                                bottom: '20%',
                                width: 3,
                                borderRadius: '0 3px 3px 0',
                                bgcolor: TOKENS.accent,
                              }
                            : undefined,
                        }}
                      >
                        <ListItemIcon
                          sx={{
                            minWidth: 32,
                            color: ativo ? TOKENS.accent : TOKENS.fgMuted,
                          }}
                        >
                          <Icone sx={{ fontSize: 19 }} />
                        </ListItemIcon>
                        <ListItemText
                          primary={item.titulo}
                          primaryTypographyProps={{
                            fontSize: 13.5,
                            fontWeight: ativo ? 600 : 500,
                            color: item.disponivel ? 'inherit' : TOKENS.fgMuted,
                          }}
                        />
                        {!item.disponivel && (
                          <Typography
                            className="dado-tecnico"
                            sx={{
                              fontSize: '0.625rem',
                              px: 0.75,
                              py: 0.15,
                              borderRadius: '4px',
                              bgcolor: TOKENS.bgCanvas,
                              border: `1px solid ${TOKENS.borderSubtle}`,
                              color: TOKENS.fgMuted,
                            }}
                          >
                            breve
                          </Typography>
                        )}
                      </ListItemButton>
                    );
                  })}
                </List>
              </Box>
            ))}
          </Stack>
        </Box>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1, p: { xs: 2, sm: 3.5 }, minWidth: 0, maxWidth: 1360 }}>
        <Toolbar sx={{ minHeight: '56px !important' }} />
        <Outlet key={empresaAtivaId || 'global'} />
      </Box>

      <ModalAlterarSenha aberto={modalSenhaAberto} aoFechar={() => setModalSenhaAberto(false)} />
    </Box>
  );
}
