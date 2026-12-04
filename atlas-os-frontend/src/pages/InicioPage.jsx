import { useNavigate } from 'react-router-dom';
import { Box, Button, Paper, Stack, Typography } from '@mui/material';
import ArrowForwardOutlined from '@mui/icons-material/ArrowForwardOutlined';
import PeopleOutline from '@mui/icons-material/PeopleOutline';
import GroupOutlined from '@mui/icons-material/GroupOutlined';
import { useAuth } from '../contexts/AuthContext';
import { TOKENS } from '../theme/temaCorporativo';

export function InicioPage() {
  const { usuario, temPerfil } = useAuth();
  const navigate = useNavigate();

  const atalhos = [
    {
      titulo: 'Clientes e Aparelhos',
      descricao: 'Cadastre clientes, consulte por CPF/telefone e vincule dispositivos ao catálogo.',
      rota: '/clientes',
      rotuloBotao: 'Abrir clientes',
      icone: PeopleOutline,
      visivel: temPerfil('GERENTE', 'TECNICO', 'ATENDENTE'),
    },
    {
      titulo: 'Usuários da Empresa',
      descricao: 'Gerencie acessos de gerentes, técnicos e atendentes da sua assistência.',
      rota: '/usuarios',
      rotuloBotao: 'Gerenciar equipe',
      icone: GroupOutlined,
      visivel: temPerfil('SUPER_ADMIN', 'GERENTE'),
    },
  ].filter((a) => a.visivel);

  return (
    <Stack spacing={4}>
      <Stack spacing={1}>
        <Typography className="dado-tecnico" sx={{ color: TOKENS.accent, fontWeight: 600 }}>
          PAINEL OPERACIONAL
        </Typography>
        <Typography variant="h4" component="h1" sx={{ fontSize: 'clamp(1.5rem, 2vw, 1.875rem)' }}>
          Bem-vindo, {usuario?.nome}
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ maxWidth: 580 }}>
          Sessão autenticada com sucesso{usuario?.nomeEmpresa ? ` — ${usuario.nomeEmpresa}` : ' no escopo global SaaS'}.
        </Typography>
      </Stack>

      <Box
        sx={{
          display: 'grid',
          gridTemplateColumns: { xs: '1fr', md: '7fr 5fr' },
          gap: 3,
          alignItems: 'start',
        }}
      >
        <Stack spacing={2}>
          <Typography
            sx={{
              fontSize: '0.72rem',
              fontWeight: 600,
              letterSpacing: '0.06em',
              textTransform: 'uppercase',
              color: TOKENS.fgMuted,
            }}
          >
            Módulos disponíveis
          </Typography>

          {atalhos.map((atalho) => {
            const Icone = atalho.icone;
            return (
              <Paper
                key={atalho.rota}
                variant="outlined"
                sx={{
                  p: 2.5,
                  display: 'flex',
                  flexDirection: { xs: 'column', sm: 'row' },
                  justifyContent: 'space-between',
                  alignItems: { sm: 'center' },
                  gap: 2,
                  transition: 'border-color 150ms cubic-bezier(0.22, 1, 0.36, 1)',
                  '&:hover': { borderColor: TOKENS.borderStrong },
                }}
              >
                <Stack direction="row" spacing={2} alignItems="flex-start">
                  <Box
                    sx={{
                      width: 38,
                      height: 38,
                      borderRadius: '8px',
                      bgcolor: TOKENS.bgSubtle,
                      color: TOKENS.fgPrimary,
                      display: 'grid',
                      placeItems: 'center',
                      flexShrink: 0,
                    }}
                  >
                    <Icone fontSize="small" />
                  </Box>
                  <Box>
                    <Typography variant="subtitle1" fontWeight={600}>
                      {atalho.titulo}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      {atalho.descricao}
                    </Typography>
                  </Box>
                </Stack>

                <Button
                  variant="outlined"
                  color="inherit"
                  endIcon={<ArrowForwardOutlined fontSize="small" />}
                  onClick={() => navigate(atalho.rota)}
                  sx={{ flexShrink: 0 }}
                >
                  {atalho.rotuloBotao}
                </Button>
              </Paper>
            );
          })}
        </Stack>

        <Paper variant="outlined" sx={{ p: 3, bgcolor: TOKENS.bgSurface }}>
          <Stack spacing={2}>
            <Typography
              sx={{
                fontSize: '0.72rem',
                fontWeight: 600,
                letterSpacing: '0.06em',
                textTransform: 'uppercase',
                color: TOKENS.fgMuted,
              }}
            >
              Resumo da sessão
            </Typography>

            <Stack spacing={1.5}>
              <Box>
                <Typography variant="caption" color="text.secondary">
                  E-mail autenticado
                </Typography>
                <Typography className="dado-tecnico" color="text.primary">
                  {usuario?.email}
                </Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">
                  Perfil de acesso
                </Typography>
                <Typography className="dado-tecnico" sx={{ color: TOKENS.accent, fontWeight: 600 }}>
                  {usuario?.perfil}
                </Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">
                  Assistência vinculada
                </Typography>
                <Typography variant="body2" fontWeight={500}>
                  {usuario?.nomeEmpresa || 'Acesso global (SUPER_ADMIN)'}
                </Typography>
              </Box>
            </Stack>
          </Stack>
        </Paper>
      </Box>
    </Stack>
  );
}
