import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Chip,
  MenuItem,
  Paper,
  Skeleton,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TextField,
  ToggleButton,
  ToggleButtonGroup,
  Typography,
} from '@mui/material';
import AddOutlined from '@mui/icons-material/AddOutlined';
import ViewKanbanOutlined from '@mui/icons-material/ViewKanbanOutlined';
import ViewListOutlined from '@mui/icons-material/ViewListOutlined';
import VisibilityOutlined from '@mui/icons-material/VisibilityOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { ordemServicoService } from '../services/ordemServicoService';
import { TOKENS } from '../theme/temaCorporativo';

export const STATUS_OS_META = {
  ABERTA: { rotulo: 'Aberta', cor: 'default' },
  EM_ANALISE: { rotulo: 'Em Análise', cor: 'info' },
  AGUARDANDO_APROVACAO: { rotulo: 'Aguard. Aprovação', cor: 'warning' },
  APROVADA: { rotulo: 'Aprovada', cor: 'primary' },
  EM_REPARO: { rotulo: 'Em Reparo', cor: 'secondary' },
  CONCLUIDA: { rotulo: 'Concluída', cor: 'success' },
  ENTREGUE: { rotulo: 'Entregue', cor: 'success' },
  CANCELADA: { rotulo: 'Cancelada', cor: 'error' },
};

const COLUNAS_KANBAN = [
  'ABERTA',
  'EM_ANALISE',
  'AGUARDANDO_APROVACAO',
  'APROVADA',
  'EM_REPARO',
  'CONCLUIDA',
];

const formatarMoeda = (valor) =>
  new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(Number(valor || 0));

const formatarData = (iso) => {
  if (!iso) return '—';
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? '—' : new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short' }).format(d);
};

export function OrdensServicoPage() {
  const navigate = useNavigate();

  const [modo, setModo] = useState('lista');
  const [statusFiltro, setStatusFiltro] = useState('');
  const [ordens, setOrdens] = useState([]);
  const [totalElementos, setTotalElementos] = useState(0);
  const [pagina, setPagina] = useState(0);
  const [tamanhoPagina, setTamanhoPagina] = useState(10);
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState('');

  const carregarOrdens = useCallback(async (statusAtual, pageAtual, sizeAtual, modoAtual, silencioso = false) => {
    if (!silencioso) {
      setCarregando(true);
      setErroLista('');
    }
    try {
      const filtros = statusAtual ? { status: statusAtual } : {};
      const sizeEfetivo = modoAtual === 'kanban' ? 50 : sizeAtual;
      const pageEfetiva = modoAtual === 'kanban' ? 0 : pageAtual;
      const resp = await ordemServicoService.listar(filtros, { page: pageEfetiva, size: sizeEfetivo });
      setOrdens(resp.content);
      setTotalElementos(resp.totalElements);
    } catch (error) {
      if (!silencioso) {
        setErroLista(extrairProblemaApi(error).mensagem);
      }
    } finally {
      if (!silencioso) {
        setCarregando(false);
      }
    }
  }, []);

  useEffect(() => {
    carregarOrdens(statusFiltro, pagina, tamanhoPagina, modo, false);
  }, [statusFiltro, pagina, tamanhoPagina, modo, carregarOrdens]);

  const possuiOsAguardandoAprovacao = ordens.some((item) => item.status === 'AGUARDANDO_APROVACAO');

  useEffect(() => {
    const aoRetomarFoco = () => {
      if (document.visibilityState === 'visible') {
        carregarOrdens(statusFiltro, pagina, tamanhoPagina, modo, true);
      }
    };

    window.addEventListener('focus', aoRetomarFoco);
    document.addEventListener('visibilitychange', aoRetomarFoco);

    let intervaloId = null;
    if (possuiOsAguardandoAprovacao) {
      intervaloId = window.setInterval(() => {
        if (document.visibilityState === 'visible') {
          carregarOrdens(statusFiltro, pagina, tamanhoPagina, modo, true);
        }
      }, 15000);
    }

    return () => {
      window.removeEventListener('focus', aoRetomarFoco);
      document.removeEventListener('visibilitychange', aoRetomarFoco);
      if (intervaloId) {
        window.clearInterval(intervaloId);
      }
    };
  }, [statusFiltro, pagina, tamanhoPagina, modo, possuiOsAguardandoAprovacao, carregarOrdens]);

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2}>
        <Box>
          <Typography variant="h5" component="h1">
            Ordens de Serviço
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Acompanhe a fila de bancada, orçamentos e entregas da assistência
          </Typography>
        </Box>
        <Button variant="contained" startIcon={<AddOutlined />} onClick={() => navigate('/ordens-servico/nova')}>
          Nova OS
        </Button>
      </Stack>

      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2}>
        <TextField
          select
          size="small"
          label="Filtrar por status"
          value={statusFiltro}
          onChange={(e) => {
            setStatusFiltro(e.target.value);
            setPagina(0);
          }}
          sx={{ minWidth: 230, bgcolor: 'background.paper' }}
        >
          <MenuItem value="">Todos os status</MenuItem>
          {Object.entries(STATUS_OS_META).map(([chave, meta]) => (
            <MenuItem key={chave} value={chave}>
              {meta.rotulo}
            </MenuItem>
          ))}
        </TextField>

        <ToggleButtonGroup
          size="small"
          exclusive
          value={modo}
          onChange={(_, novoModo) => {
            if (novoModo) setModo(novoModo);
          }}
          aria-label="Modo de visualização"
        >
          <ToggleButton value="lista" aria-label="Visualização em lista">
            <ViewListOutlined fontSize="small" sx={{ mr: 0.75 }} />
            Fila
          </ToggleButton>
          <ToggleButton value="kanban" aria-label="Visualização em Kanban">
            <ViewKanbanOutlined fontSize="small" sx={{ mr: 0.75 }} />
            Kanban
          </ToggleButton>
        </ToggleButtonGroup>
      </Stack>

      {erroLista && <Alert severity="error">{erroLista}</Alert>}

      {modo === 'lista' ? (
        <Paper variant="outlined">
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>OS</TableCell>
                  <TableCell>Cliente</TableCell>
                  <TableCell>Aparelho</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Total</TableCell>
                  <TableCell>Abertura</TableCell>
                  <TableCell align="right">Ações</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {carregando ? (
                  [0, 1, 2, 3].map((linha) => (
                    <TableRow key={linha}>
                      <TableCell><Skeleton variant="text" width={48} /></TableCell>
                      <TableCell><Skeleton variant="text" width="70%" /></TableCell>
                      <TableCell><Skeleton variant="text" width="65%" /></TableCell>
                      <TableCell><Skeleton variant="rounded" width={92} height={22} /></TableCell>
                      <TableCell align="right"><Skeleton variant="text" width={72} sx={{ ml: 'auto' }} /></TableCell>
                      <TableCell><Skeleton variant="text" width={70} /></TableCell>
                      <TableCell align="right"><Skeleton variant="rounded" width={88} height={26} sx={{ ml: 'auto' }} /></TableCell>
                    </TableRow>
                  ))
                ) : ordens.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} align="center" sx={{ py: 4 }}>
                      <Typography variant="body2" color="text.secondary">
                        Nenhuma ordem de serviço encontrada.
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  ordens.map((os) => {
                    const meta = STATUS_OS_META[os.status] || { rotulo: os.status, cor: 'default' };
                    return (
                      <TableRow
                        key={os.id}
                        hover
                        onClick={() => navigate(`/ordens-servico/${os.id}`)}
                        sx={{ cursor: 'pointer' }}
                      >
                        <TableCell className="dado-tecnico" sx={{ fontWeight: 600, color: TOKENS.accent }}>
                          #{os.id}
                        </TableCell>
                        <TableCell sx={{ fontWeight: 500 }}>{os.nomeCliente}</TableCell>
                        <TableCell>{os.descricaoAparelho}</TableCell>
                        <TableCell>
                          <Chip label={meta.rotulo} size="small" color={meta.cor} variant="outlined" />
                        </TableCell>
                        <TableCell align="right" className="dado-tecnico" sx={{ fontWeight: 600 }}>
                          {formatarMoeda(os.valorTotal)}
                        </TableCell>
                        <TableCell className="dado-tecnico">{formatarData(os.criadoEm)}</TableCell>
                        <TableCell align="right">
                          <Button
                            variant="outlined"
                            size="small"
                            startIcon={<VisibilityOutlined fontSize="small" />}
                            aria-label={`Visualizar OS #${os.id}`}
                            onClick={(e) => {
                              e.stopPropagation();
                              navigate(`/ordens-servico/${os.id}`);
                            }}
                          >
                            Visualizar
                          </Button>
                        </TableCell>
                      </TableRow>
                    );
                  })
                )}
              </TableBody>
            </Table>
          </TableContainer>

          <TablePagination
            component="div"
            count={totalElementos}
            page={pagina}
            onPageChange={(_, novaPagina) => setPagina(novaPagina)}
            rowsPerPage={tamanhoPagina}
            onRowsPerPageChange={(e) => {
              setTamanhoPagina(parseInt(e.target.value, 10));
              setPagina(0);
            }}
            rowsPerPageOptions={[5, 10, 25]}
            labelRowsPerPage="Linhas por página:"
            labelDisplayedRows={({ from, to, count }) => `${from}–${to} de ${count !== -1 ? count : `mais de ${to}`}`}
          />
        </Paper>
      ) : (
        <Box
          sx={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(230px, 1fr))',
            gap: 2,
            alignItems: 'start',
          }}
        >
          {COLUNAS_KANBAN.map((statusColuna) => {
            const meta = STATUS_OS_META[statusColuna];
            const itensColuna = ordens.filter((o) => o.status === statusColuna);
            return (
              <Paper
                key={statusColuna}
                variant="outlined"
                sx={{ p: 1.5, bgcolor: TOKENS.bgSubtle, minHeight: 240 }}
              >
                <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 1.5, px: 0.5 }}>
                  <Typography variant="caption" fontWeight={700} sx={{ textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                    {meta.rotulo}
                  </Typography>
                  <Typography className="dado-tecnico" sx={{ color: TOKENS.fgMuted }}>
                    {itensColuna.length}
                  </Typography>
                </Stack>

                <Stack spacing={1.25}>
                  {itensColuna.length === 0 ? (
                    <Typography variant="caption" color="text.secondary" sx={{ px: 0.5 }}>
                      Sem ordens nesta etapa
                    </Typography>
                  ) : (
                    itensColuna.map((os) => (
                      <Paper
                        key={os.id}
                        variant="outlined"
                        onClick={() => navigate(`/ordens-servico/${os.id}`)}
                        sx={{
                          p: 1.5,
                          cursor: 'pointer',
                          bgcolor: TOKENS.bgSurface,
                          '&:hover': { borderColor: TOKENS.accent },
                        }}
                      >
                        <Stack spacing={0.5}>
                          <Stack direction="row" justifyContent="space-between">
                            <Typography className="dado-tecnico" sx={{ color: TOKENS.accent, fontWeight: 600 }}>
                              #{os.id}
                            </Typography>
                            <Typography className="dado-tecnico" sx={{ fontWeight: 600 }}>
                              {formatarMoeda(os.valorTotal)}
                            </Typography>
                          </Stack>
                          <Typography variant="body2" fontWeight={600}>
                            {os.nomeCliente}
                          </Typography>
                          <Typography variant="caption" color="text.secondary">
                            {os.descricaoAparelho}
                          </Typography>
                          <Box sx={{ pt: 0.75, display: 'flex', justifyContent: 'flex-end' }}>
                            <Button
                              size="small"
                              variant="text"
                              startIcon={<VisibilityOutlined fontSize="inherit" />}
                              aria-label={`Visualizar OS #${os.id}`}
                              onClick={(e) => {
                                e.stopPropagation();
                                navigate(`/ordens-servico/${os.id}`);
                              }}
                              sx={{ py: 0.25, px: 0.75, fontSize: '0.75rem' }}
                            >
                              Visualizar
                            </Button>
                          </Box>
                        </Stack>
                      </Paper>
                    ))
                  )}
                </Stack>
              </Paper>
            );
          })}
        </Box>
      )}
    </Stack>
  );
}
