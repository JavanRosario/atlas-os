import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  Paper,
  Skeleton,
  Snackbar,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined';
import PictureAsPdfOutlined from '@mui/icons-material/PictureAsPdfOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { ordemServicoService } from '../services/ordemServicoService';
import { STATUS_OS_META } from './OrdensServicoPage';
import { TOKENS } from '../theme/temaCorporativo';

const formatarMoeda = (valor) =>
  new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(Number(valor || 0));

const formatarDataHora = (iso) => {
  if (!iso) return '—';
  const d = new Date(iso);
  return Number.isNaN(d.getTime())
    ? '—'
    : new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' }).format(d);
};

export function OrdemServicoDetalhePage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [os, setOs] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [executandoAcao, setExecutandoAcao] = useState(false);
  const [erro, setErro] = useState('');
  const [snackbar, setSnackbar] = useState({ aberto: false, mensagem: '', severidade: 'success' });

  const [modalOrcamento, setModalOrcamento] = useState(false);
  const [modalConclusao, setModalConclusao] = useState(false);
  const [garantiaDias, setGarantiaDias] = useState('90');

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm({
    defaultValues: { laudoTecnico: '', valorMaoDeObra: '', valorDesconto: '0' },
  });

  const carregarOs = useCallback(async () => {
    setCarregando(true);
    setErro('');
    try {
      const detalhe = await ordemServicoService.buscarDetalhe(id);
      setOs(detalhe);
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregando(false);
    }
  }, [id]);

  useEffect(() => {
    carregarOs();
  }, [carregarOs]);

  const executarTransicao = async (fn, mensagemSucesso) => {
    setExecutandoAcao(true);
    setErro('');
    try {
      const atualizada = await fn();
      setOs(atualizada);
      setSnackbar({ aberto: true, mensagem: mensagemSucesso, severidade: 'success' });
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    } finally {
      setExecutandoAcao(false);
    }
  };

  const aoSalvarOrcamento = async (dados) => {
    await executarTransicao(
      () =>
        ordemServicoService.registrarOrcamento(os.id, {
          laudoTecnico: dados.laudoTecnico.trim(),
          valorMaoDeObra: Number(dados.valorMaoDeObra),
          valorDesconto: dados.valorDesconto ? Number(dados.valorDesconto) : 0,
        }),
      'Orçamento registrado e enviado para aprovação!'
    );
    setModalOrcamento(false);
  };

  const aoConcluir = async () => {
    await executarTransicao(
      () => ordemServicoService.concluir(os.id, garantiaDias ? Number(garantiaDias) : null),
      'Reparo concluído com sucesso!'
    );
    setModalConclusao(false);
  };

  const baixarDocumento = async (tipo) => {
    try {
      await ordemServicoService.baixarPdf(os.id, tipo);
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    }
  };

  if (carregando) {
    return (
      <Stack spacing={3}>
        <Skeleton variant="text" width={260} height={38} />
        <Skeleton variant="rounded" height={240} />
      </Stack>
    );
  }

  if (!os) {
    return (
      <Stack spacing={2}>
        {erro && <Alert severity="error">{erro}</Alert>}
        <Button variant="outlined" onClick={() => navigate('/ordens-servico')} sx={{ alignSelf: 'flex-start' }}>
          Voltar à fila
        </Button>
      </Stack>
    );
  }

  const meta = STATUS_OS_META[os.status] || { rotulo: os.status, cor: 'default' };
  const podeEmitirGarantia = os.status === 'CONCLUIDA' || os.status === 'ENTREGUE';

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" alignItems={{ md: 'center' }} spacing={2}>
        <Stack spacing={0.5}>
          <Stack direction="row" spacing={1.5} alignItems="center">
            <Typography variant="h5" component="h1">
              Ordem de Serviço #{os.id}
            </Typography>
            <Chip label={meta.rotulo} size="small" color={meta.cor} variant="outlined" />
          </Stack>
          <Typography className="dado-tecnico" color="text.secondary">
            Código público: {os.codigoPublico}
          </Typography>
        </Stack>

        <Stack direction="row" spacing={1} flexWrap="wrap">
          <Button
            variant="outlined"
            size="small"
            startIcon={<PictureAsPdfOutlined fontSize="small" />}
            onClick={() => baixarDocumento('ENTRADA')}
          >
            PDF Entrada
          </Button>
          {podeEmitirGarantia && (
            <Button
              variant="outlined"
              size="small"
              startIcon={<PictureAsPdfOutlined fontSize="small" />}
              onClick={() => baixarDocumento('GARANTIA')}
            >
              PDF Garantia
            </Button>
          )}
          <Button
            variant="outlined"
            color="inherit"
            size="small"
            startIcon={<ArrowBackOutlined fontSize="small" />}
            onClick={() => navigate('/ordens-servico')}
          >
            Fila
          </Button>
        </Stack>
      </Stack>

      {erro && (
        <Alert severity="error" onClose={() => setErro('')}>
          {erro}
        </Alert>
      )}

      {/* Barra de ações de status */}
      <Paper variant="outlined" sx={{ p: 2, display: 'flex', gap: 1.5, flexWrap: 'wrap', alignItems: 'center' }}>
        <Typography variant="caption" fontWeight={700} color="text.secondary" sx={{ mr: 1, textTransform: 'uppercase' }}>
          Ações da etapa:
        </Typography>
        {os.status === 'ABERTA' && (
          <Button
            variant="contained"
            size="small"
            disabled={executandoAcao}
            onClick={() => executarTransicao(() => ordemServicoService.iniciarAnalise(os.id), 'Análise técnica iniciada!')}
          >
            Iniciar Análise
          </Button>
        )}
        {os.status === 'EM_ANALISE' && (
          <Button
            variant="contained"
            size="small"
            disabled={executandoAcao}
            onClick={() => {
              reset({
                laudoTecnico: os.laudoTecnico || '',
                valorMaoDeObra: os.valorMaoDeObra ? String(os.valorMaoDeObra) : '',
                valorDesconto: os.valorDesconto ? String(os.valorDesconto) : '0',
              });
              setModalOrcamento(true);
            }}
          >
            Registrar Orçamento
          </Button>
        )}
        {os.status === 'AGUARDANDO_APROVACAO' && (
          <Button
            variant="contained"
            size="small"
            disabled={executandoAcao}
            onClick={() => executarTransicao(() => ordemServicoService.aprovar(os.id), 'Orçamento aprovado!')}
          >
            Aprovar Orçamento
          </Button>
        )}
        {os.status === 'APROVADA' && (
          <Button
            variant="contained"
            size="small"
            disabled={executandoAcao}
            onClick={() => executarTransicao(() => ordemServicoService.iniciarReparo(os.id), 'Reparo iniciado!')}
          >
            Iniciar Reparo
          </Button>
        )}
        {os.status === 'EM_REPARO' && (
          <Button variant="contained" size="small" disabled={executandoAcao} onClick={() => setModalConclusao(true)}>
            Concluir Reparo
          </Button>
        )}
        {os.status === 'CONCLUIDA' && (
          <Button
            variant="contained"
            size="small"
            disabled={executandoAcao}
            onClick={() => executarTransicao(() => ordemServicoService.entregar(os.id), 'Aparelho entregue ao cliente!')}
          >
            Registrar Entrega
          </Button>
        )}
        {['ABERTA', 'EM_ANALISE', 'AGUARDANDO_APROVACAO', 'APROVADA'].includes(os.status) && (
          <Button
            variant="outlined"
            color="error"
            size="small"
            disabled={executandoAcao}
            onClick={() =>
              executarTransicao(() => ordemServicoService.cancelar(os.id, 'Cancelada pelo operador.'), 'OS cancelada.')
            }
          >
            Cancelar OS
          </Button>
        )}
      </Paper>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', lg: '8fr 4fr' }, gap: 3, alignItems: 'start' }}>
        <Stack spacing={2.5}>
          <Paper variant="outlined" sx={{ p: 3 }}>
            <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 2.5 }}>
              <Box>
                <Typography variant="caption" color="text.secondary">Cliente</Typography>
                <Typography variant="subtitle1" fontWeight={600}>{os.nomeCliente}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Aparelho</Typography>
                <Typography variant="subtitle1" fontWeight={600}>
                  {os.marcaAparelho} {os.modeloAparelho}
                </Typography>
              </Box>
            </Box>

            <Divider sx={{ my: 2.5 }} />

            <Stack spacing={2}>
              <Box>
                <Typography variant="caption" color="text.secondary">Relato do cliente</Typography>
                <Typography variant="body2">{os.relatoCliente}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Laudo técnico</Typography>
                <Typography variant="body2" color={os.laudoTecnico ? 'text.primary' : 'text.secondary'}>
                  {os.laudoTecnico || 'Aguardando diagnóstico técnico.'}
                </Typography>
              </Box>
              {os.checklistEntrada && (
                <Box>
                  <Typography variant="caption" color="text.secondary">Checklist de entrada</Typography>
                  <Typography className="dado-tecnico" color="text.secondary">
                    Liga: {os.checklistEntrada.liga ? 'Sim' : 'Não'} • Tela quebrada:{' '}
                    {os.checklistEntrada.telaQuebrada ? 'Sim' : 'Não'} • Carregador:{' '}
                    {os.checklistEntrada.carregadorIncluso ? 'Sim' : 'Não'} • Chip:{' '}
                    {os.checklistEntrada.chipIncluso ? 'Sim' : 'Não'}
                  </Typography>
                </Box>
              )}
            </Stack>

            <Divider sx={{ my: 2.5 }} />

            <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 2 }}>
              <Box>
                <Typography variant="caption" color="text.secondary">Mão de obra</Typography>
                <Typography className="dado-tecnico">{formatarMoeda(os.valorMaoDeObra)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Peças</Typography>
                <Typography className="dado-tecnico">{formatarMoeda(os.valorPecas)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Desconto</Typography>
                <Typography className="dado-tecnico">{formatarMoeda(os.valorDesconto)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Total</Typography>
                <Typography className="dado-tecnico" sx={{ fontWeight: 700, color: TOKENS.accent }}>
                  {formatarMoeda(os.valorTotal)}
                </Typography>
              </Box>
            </Box>

            {os.garantiaDias > 0 && (
              <Alert severity="info" sx={{ mt: 2.5 }}>
                Garantia de <strong>{os.garantiaDias} dias</strong>
                {os.garantiaAte ? ` (válida até ${formatarDataHora(os.garantiaAte)})` : ''}.
              </Alert>
            )}
          </Paper>
        </Stack>

        {/* Timeline de histórico */}
        <Paper variant="outlined" sx={{ p: 3 }}>
          <Typography
            sx={{
              fontSize: '0.72rem',
              fontWeight: 600,
              letterSpacing: '0.06em',
              textTransform: 'uppercase',
              color: TOKENS.fgMuted,
              mb: 2,
            }}
          >
            Linha do Tempo
          </Typography>
          <Stack spacing={2}>
            {(os.historico || []).map((item) => {
              const metaItem = STATUS_OS_META[item.statusNovo] || { rotulo: item.statusNovo };
              return (
                <Box
                  key={item.id}
                  sx={{
                    pl: 2,
                    borderLeft: `2px solid ${TOKENS.accent}`,
                  }}
                >
                  <Typography variant="body2" fontWeight={600}>
                    {metaItem.rotulo}
                  </Typography>
                  <Typography variant="caption" color="text.secondary" display="block">
                    {item.observacao}
                  </Typography>
                  <Typography className="dado-tecnico" sx={{ fontSize: '0.7rem', color: TOKENS.fgMuted }}>
                    {formatarDataHora(item.ocorridoEm)}
                  </Typography>
                </Box>
              );
            })}
          </Stack>
        </Paper>
      </Box>

      {/* Modal Orçamento */}
      <Dialog open={modalOrcamento} onClose={() => setModalOrcamento(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Registrar Laudo e Orçamento</DialogTitle>
        <form onSubmit={handleSubmit(aoSalvarOrcamento)} noValidate>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              <TextField
                label="Laudo Técnico"
                fullWidth
                multiline
                minRows={3}
                error={Boolean(errors.laudoTecnico)}
                helperText={errors.laudoTecnico?.message}
                {...register('laudoTecnico', { required: 'Informe o laudo técnico.' })}
              />
              <Stack direction="row" spacing={2}>
                <TextField
                  label="Mão de Obra (R$)"
                  type="number"
                  fullWidth
                  error={Boolean(errors.valorMaoDeObra)}
                  helperText={errors.valorMaoDeObra?.message}
                  {...register('valorMaoDeObra', { required: 'Informe o valor de mão de obra.' })}
                />
                <TextField
                  label="Desconto (R$)"
                  type="number"
                  fullWidth
                  {...register('valorDesconto')}
                />
              </Stack>
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setModalOrcamento(false)} color="inherit">Cancelar</Button>
            <Button type="submit" variant="contained" disabled={executandoAcao}>
              {executandoAcao ? <CircularProgress size={18} color="inherit" /> : 'Salvar Orçamento'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      {/* Modal Conclusão */}
      <Dialog open={modalConclusao} onClose={() => setModalConclusao(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Concluir Reparo</DialogTitle>
        <DialogContent>
          <TextField
            label="Prazo de Garantia (dias)"
            type="number"
            fullWidth
            value={garantiaDias}
            onChange={(e) => setGarantiaDias(e.target.value)}
            sx={{ mt: 1 }}
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2.5 }}>
          <Button onClick={() => setModalConclusao(false)} color="inherit">Cancelar</Button>
          <Button variant="contained" disabled={executandoAcao} onClick={aoConcluir}>
            Confirmar Conclusão
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar
        open={snackbar.aberto}
        autoHideDuration={4000}
        onClose={() => setSnackbar((p) => ({ ...p, aberto: false }))}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity={snackbar.severidade} variant="filled" onClose={() => setSnackbar((p) => ({ ...p, aberto: false }))}>
          {snackbar.mensagem}
        </Alert>
      </Snackbar>
    </Stack>
  );
}
