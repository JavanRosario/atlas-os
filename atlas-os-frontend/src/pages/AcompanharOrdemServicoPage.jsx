import { useCallback, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Container,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  Paper,
  Skeleton,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import BuildOutlined from '@mui/icons-material/BuildOutlined';
import CancelOutlined from '@mui/icons-material/CancelOutlined';
import CheckCircleOutlineOutlined from '@mui/icons-material/CheckCircleOutlineOutlined';
import RefreshOutlined from '@mui/icons-material/RefreshOutlined';
import ScheduleOutlined from '@mui/icons-material/ScheduleOutlined';
import SearchOffOutlined from '@mui/icons-material/SearchOffOutlined';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import WhatsApp from '@mui/icons-material/WhatsApp';
import { extrairProblemaApi } from '../api/apiClient';
import { portalPublicoService } from '../services/portalPublicoService';
import { STATUS_OS_META } from './OrdensServicoPage';
import { TOKENS } from '../theme/temaCorporativo';
import { formatarMoedaExibicao } from '../utils/moeda';

const LIMITE_MOTIVO_REPROVACAO = 450;

const formatarDataHora = (iso) => {
  if (!iso) return '—';
  const data = new Date(iso);
  return Number.isNaN(data.getTime())
    ? '—'
    : new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' }).format(data);
};

const formatarData = (iso) => {
  if (!iso) return '—';
  const data = new Date(iso);
  return Number.isNaN(data.getTime())
    ? '—'
    : new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short' }).format(data);
};

const montarUrlWhatsAppAssistencia = (telefone, codigoPublico) => {
  const digitos = String(telefone || '').replace(/\D/g, '');
  if (!digitos) return null;
  const numeroComDdi = digitos.startsWith('55') && digitos.length >= 12 ? digitos : `55${digitos}`;
  const mensagem = `Olá! Gostaria de falar sobre a minha Ordem de Serviço (${codigoPublico}).`;
  return `https://wa.me/${numeroComDdi}?text=${encodeURIComponent(mensagem)}`;
};

export function AcompanharOrdemServicoPage() {
  const { codigo } = useParams();

  const [os, setOs] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [naoEncontrada, setNaoEncontrada] = useState(false);
  const [erroRede, setErroRede] = useState('');
  const [erroAcao, setErroAcao] = useState('');
  const [mensagemSucesso, setMensagemSucesso] = useState('');
  const [executandoAcao, setExecutandoAcao] = useState(false);

  const [modalReprovacaoAberto, setModalReprovacaoAberto] = useState(false);
  const [motivoReprovacao, setMotivoReprovacao] = useState('');

  const carregarOs = useCallback(async () => {
    setCarregando(true);
    setNaoEncontrada(false);
    setErroRede('');
    setErroAcao('');
    try {
      const dados = await portalPublicoService.consultar(codigo);
      setOs(dados);
    } catch (error) {
      const status = error?.response?.status;
      if (status === 404) {
        setNaoEncontrada(true);
        setOs(null);
      } else {
        setErroRede(extrairProblemaApi(error).mensagem);
        setOs(null);
      }
    } finally {
      setCarregando(false);
    }
  }, [codigo]);

  useEffect(() => {
    carregarOs();
  }, [carregarOs]);

  const handleAprovarOrcamento = async () => {
    setExecutandoAcao(true);
    setErroAcao('');
    setMensagemSucesso('');
    try {
      const atualizada = await portalPublicoService.aprovarOrcamento(codigo);
      setOs(atualizada);
      setMensagemSucesso('Orçamento aprovado com sucesso! Nossa equipe dará continuidade ao atendimento.');
    } catch (error) {
      setErroAcao(extrairProblemaApi(error).mensagem);
    } finally {
      setExecutandoAcao(false);
    }
  };

  const handleAbrirModalReprovacao = () => {
    setErroAcao('');
    setMotivoReprovacao('');
    setModalReprovacaoAberto(true);
  };

  const handleConfirmarReprovacao = async () => {
    setExecutandoAcao(true);
    setErroAcao('');
    setMensagemSucesso('');
    try {
      const atualizada = await portalPublicoService.reprovarOrcamento(codigo, motivoReprovacao);
      setOs(atualizada);
      setModalReprovacaoAberto(false);
      setMotivoReprovacao('');
      setMensagemSucesso('Orçamento reprovado. A assistência técnica foi notificada.');
    } catch (error) {
      setErroAcao(extrairProblemaApi(error).mensagem);
    } finally {
      setExecutandoAcao(false);
    }
  };

  if (carregando) {
    return (
      <Box sx={{ minHeight: '100vh', bgcolor: TOKENS.bgCanvas, py: { xs: 2.5, sm: 4 } }}>
        <Container maxWidth="sm">
          <Stack spacing={2.5} data-testid="acompanhar-os-skeleton">
            <Paper variant="outlined" sx={{ p: 2.5 }}>
              <Skeleton variant="text" width="55%" height={30} />
              <Skeleton variant="text" width="40%" height={22} />
            </Paper>
            <Paper variant="outlined" sx={{ p: 2.5 }}>
              <Skeleton variant="text" width="70%" height={32} />
              <Skeleton variant="rounded" height={96} sx={{ mt: 1.5 }} />
            </Paper>
            <Paper variant="outlined" sx={{ p: 2.5 }}>
              <Skeleton variant="text" width="45%" height={24} />
              <Skeleton variant="rounded" height={120} sx={{ mt: 1.5 }} />
            </Paper>
          </Stack>
        </Container>
      </Box>
    );
  }

  if (naoEncontrada) {
    return (
      <Box sx={{ minHeight: '100vh', bgcolor: TOKENS.bgCanvas, py: { xs: 4, sm: 6 } }}>
        <Container maxWidth="sm">
          <Paper variant="outlined" sx={{ p: { xs: 3, sm: 4 }, textAlign: 'center' }}>
            <SearchOffOutlined sx={{ fontSize: 44, color: TOKENS.fgMuted, mb: 1.5 }} />
            <Typography variant="h6" gutterBottom>
              Ordem de Serviço não encontrada
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Não localizamos nenhuma OS para o código informado. O link pode estar incorreto, incompleto ou expirado.
              Verifique com a assistência técnica responsável.
            </Typography>
          </Paper>
        </Container>
      </Box>
    );
  }

  if (erroRede || !os) {
    return (
      <Box sx={{ minHeight: '100vh', bgcolor: TOKENS.bgCanvas, py: { xs: 4, sm: 6 } }}>
        <Container maxWidth="sm">
          <Paper variant="outlined" sx={{ p: { xs: 3, sm: 4 } }}>
            <Stack spacing={2} alignItems="flex-start">
              <Typography variant="h6">Não foi possível carregar o acompanhamento</Typography>
              <Alert severity="error" sx={{ width: '100%' }}>
                {erroRede || 'Ocorreu um erro inesperado ao consultar a Ordem de Serviço.'}
              </Alert>
              <Button
                variant="contained"
                startIcon={<RefreshOutlined fontSize="small" />}
                onClick={carregarOs}
              >
                Tentar novamente
              </Button>
            </Stack>
          </Paper>
        </Container>
      </Box>
    );
  }

  const metaStatus = STATUS_OS_META[os.status] || { rotulo: os.status, cor: 'default' };
  const rotuloStatus = os.descricaoStatus || metaStatus.rotulo;
  const urlWhatsAppEmpresa = montarUrlWhatsAppAssistencia(os.telefoneEmpresa, os.codigoPublico || codigo);

  const possuiOrcamento =
    Boolean(os.laudoTecnico) ||
    Number(os.valorMaoDeObra || 0) > 0 ||
    Number(os.valorPecas || 0) > 0 ||
    Number(os.valorTotal || 0) > 0 ||
    os.podeAprovarOuReprovar === true;

  const nomeAparelho = [os.marcaAparelho, os.modeloAparelho].filter(Boolean).join(' ');

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: TOKENS.bgCanvas, py: { xs: 2.5, sm: 4 } }}>
      <Container maxWidth="sm">
        <Stack spacing={2.5}>
          {/* Cabeçalho da Assistência */}
          <Paper
            variant="outlined"
            sx={{
              p: { xs: 2.25, sm: 3 },
              borderTop: `3px solid ${TOKENS.accent}`,
            }}
          >
            <Stack
              direction={{ xs: 'column', sm: 'row' }}
              justifyContent="space-between"
              alignItems={{ xs: 'flex-start', sm: 'center' }}
              spacing={1.5}
            >
              <Box>
                <Typography variant="caption" color="text.secondary" sx={{ fontWeight: 600, letterSpacing: '0.04em', textTransform: 'uppercase' }}>
                  Acompanhamento de Ordem de Serviço
                </Typography>
                <Typography variant="h6" component="h1" sx={{ color: TOKENS.accent, mt: 0.25 }}>
                  {os.nomeEmpresa || 'Assistência Técnica'}
                </Typography>
                {os.telefoneEmpresa && (
                  <Typography variant="body2" color="text.secondary" sx={{ mt: 0.25 }}>
                    Telefone: {os.telefoneEmpresa}
                  </Typography>
                )}
              </Box>

              {urlWhatsAppEmpresa && (
                <Button
                  component="a"
                  href={urlWhatsAppEmpresa}
                  target="_blank"
                  rel="noopener noreferrer"
                  variant="outlined"
                  color="success"
                  size="small"
                  startIcon={<WhatsApp fontSize="small" />}
                  sx={{ width: { xs: '100%', sm: 'auto' } }}
                >
                  Falar no WhatsApp
                </Button>
              )}
            </Stack>
          </Paper>

          {mensagemSucesso && (
            <Alert severity="success" onClose={() => setMensagemSucesso('')}>
              {mensagemSucesso}
            </Alert>
          )}

          {erroAcao && (
            <Alert severity="error" onClose={() => setErroAcao('')}>
              {erroAcao}
            </Alert>
          )}

          {/* Saudação LGPD-safe, Status e Dados do Aparelho */}
          <Paper variant="outlined" sx={{ p: { xs: 2.25, sm: 3 } }}>
            <Stack spacing={2}>
              <Stack
                direction={{ xs: 'column', sm: 'row' }}
                justifyContent="space-between"
                alignItems={{ xs: 'flex-start', sm: 'center' }}
                spacing={1}
              >
                <Box>
                  <Typography variant="h6" component="h2">
                    Olá, {os.primeiroNomeCliente || 'Cliente'}
                  </Typography>
                  <Typography className="dado-tecnico" variant="caption" color="text.secondary">
                    Código: {os.codigoPublico || codigo}
                  </Typography>
                </Box>
                <Chip label={rotuloStatus} color={metaStatus.cor} variant="outlined" />
              </Stack>

              <Divider />

              <Stack spacing={1.5}>
                <Stack direction="row" spacing={1.25} alignItems="flex-start">
                  <SmartphoneOutlined sx={{ fontSize: 20, color: TOKENS.accent, mt: 0.2 }} />
                  <Box>
                    <Typography variant="caption" color="text.secondary" display="block">
                      Aparelho
                    </Typography>
                    <Typography variant="body1" fontWeight={600}>
                      {nomeAparelho || 'Aparelho não informado'}
                      {os.corAparelho ? ` — ${os.corAparelho}` : ''}
                    </Typography>
                  </Box>
                </Stack>

                <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 1.5 }}>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <ScheduleOutlined sx={{ fontSize: 18, color: TOKENS.fgMuted }} />
                    <Box>
                      <Typography variant="caption" color="text.secondary" display="block">
                        Data de abertura
                      </Typography>
                      <Typography variant="body2" fontWeight={500}>
                        {formatarDataHora(os.criadoEm)}
                      </Typography>
                    </Box>
                  </Stack>

                  {os.previstaEntregaEm && (
                    <Stack direction="row" spacing={1} alignItems="center">
                      <ScheduleOutlined sx={{ fontSize: 18, color: TOKENS.fgMuted }} />
                      <Box>
                        <Typography variant="caption" color="text.secondary" display="block">
                          Previsão de entrega
                        </Typography>
                        <Typography variant="body2" fontWeight={500}>
                          {formatarData(os.previstaEntregaEm)}
                        </Typography>
                      </Box>
                    </Stack>
                  )}
                </Box>

                {os.relatoCliente && (
                  <Box sx={{ bgcolor: TOKENS.bgSubtle, p: 1.5, borderRadius: 1.5 }}>
                    <Typography variant="caption" color="text.secondary" display="block">
                      Relato informado na entrada
                    </Typography>
                    <Typography variant="body2">{os.relatoCliente}</Typography>
                  </Box>
                )}
              </Stack>
            </Stack>
          </Paper>

          {/* Card de Laudo Técnico / Orçamento */}
          {possuiOrcamento && (
            <Paper
              variant="outlined"
              sx={{
                p: { xs: 2.25, sm: 3 },
                borderColor: os.podeAprovarOuReprovar ? TOKENS.accentBorder : TOKENS.borderSubtle,
                bgcolor: TOKENS.bgSurface,
              }}
            >
              <Stack spacing={2}>
                <Stack direction="row" spacing={1} alignItems="center">
                  <BuildOutlined sx={{ fontSize: 20, color: TOKENS.accent }} />
                  <Typography variant="subtitle1">Laudo Técnico e Orçamento</Typography>
                </Stack>

                {os.laudoTecnico && (
                  <Box sx={{ bgcolor: TOKENS.accentSoft, p: 1.75, borderRadius: 1.5, border: `1px solid ${TOKENS.accentBorder}` }}>
                    <Typography variant="caption" color="text.secondary" display="block" sx={{ mb: 0.25 }}>
                      Laudo técnico
                    </Typography>
                    <Typography variant="body2">{os.laudoTecnico}</Typography>
                  </Box>
                )}

                <Stack spacing={1}>
                  <Stack direction="row" justifyContent="space-between" alignItems="center">
                    <Typography variant="body2" color="text.secondary">
                      Mão de obra
                    </Typography>
                    <Typography className="dado-tecnico" variant="body2">
                      {formatarMoedaExibicao(os.valorMaoDeObra)}
                    </Typography>
                  </Stack>

                  {Number(os.valorPecas || 0) > 0 && (
                    <Stack direction="row" justifyContent="space-between" alignItems="center">
                      <Typography variant="body2" color="text.secondary">
                        Peças
                      </Typography>
                      <Typography className="dado-tecnico" variant="body2">
                        {formatarMoedaExibicao(os.valorPecas)}
                      </Typography>
                    </Stack>
                  )}

                  <Stack direction="row" justifyContent="space-between" alignItems="center">
                    <Typography variant="body2" color="text.secondary">
                      Desconto
                    </Typography>
                    <Typography className="dado-tecnico" variant="body2">
                      {formatarMoedaExibicao(os.valorDesconto)}
                    </Typography>
                  </Stack>

                  <Divider />

                  <Stack direction="row" justifyContent="space-between" alignItems="center">
                    <Typography variant="subtitle1" fontWeight={700}>
                      Valor Total
                    </Typography>
                    <Typography
                      className="dado-tecnico"
                      data-testid="valor-total-publico"
                      sx={{
                        fontFamily: TOKENS.fontMono,
                        fontWeight: 700,
                        fontSize: '1.15rem',
                        color: TOKENS.accent,
                      }}
                    >
                      {formatarMoedaExibicao(os.valorTotal)}
                    </Typography>
                  </Stack>
                </Stack>

                {os.garantiaDias > 0 && (
                  <Alert severity="info">
                    Garantia de <strong>{os.garantiaDias} dias</strong>
                    {os.garantiaAte ? ` (válida até ${formatarData(os.garantiaAte)})` : ''}.
                  </Alert>
                )}

                {os.podeAprovarOuReprovar === true && (
                  <Stack spacing={1.25} sx={{ pt: 0.5 }}>
                    <Typography variant="body2" color="text.secondary">
                      Este orçamento está aguardando a sua confirmação para prosseguirmos com o serviço.
                    </Typography>
                    <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
                      <Button
                        variant="contained"
                        color="success"
                        fullWidth
                        size="large"
                        disabled={executandoAcao}
                        startIcon={
                          executandoAcao ? (
                            <CircularProgress size={18} color="inherit" />
                          ) : (
                            <CheckCircleOutlineOutlined fontSize="small" />
                          )
                        }
                        onClick={handleAprovarOrcamento}
                      >
                        Aprovar Orçamento
                      </Button>
                      <Button
                        variant="outlined"
                        color="error"
                        fullWidth
                        size="large"
                        disabled={executandoAcao}
                        startIcon={<CancelOutlined fontSize="small" />}
                        onClick={handleAbrirModalReprovacao}
                      >
                        Reprovar Orçamento
                      </Button>
                    </Stack>
                  </Stack>
                )}
              </Stack>
            </Paper>
          )}

          {/* Linha do Tempo */}
          <Paper variant="outlined" sx={{ p: { xs: 2.25, sm: 3 } }}>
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
            {(!os.historico || os.historico.length === 0) ? (
              <Typography variant="body2" color="text.secondary">
                Nenhuma movimentação registrada até o momento.
              </Typography>
            ) : (
              <Stack spacing={2}>
                {os.historico.map((item, indice) => {
                  const metaItem = STATUS_OS_META[item.status] || { rotulo: item.status };
                  const rotuloItem = item.descricaoStatus || metaItem.rotulo;
                  return (
                    <Box
                      key={`${item.status}-${item.ocorridoEm}-${indice}`}
                      sx={{
                        pl: 2,
                        borderLeft: `2px solid ${TOKENS.accent}`,
                      }}
                    >
                      <Typography variant="body2" fontWeight={600}>
                        {rotuloItem}
                      </Typography>
                      {item.observacao && (
                        <Typography variant="body2" color="text.secondary">
                          {item.observacao}
                        </Typography>
                      )}
                      <Typography className="dado-tecnico" sx={{ fontSize: '0.72rem', color: TOKENS.fgMuted, mt: 0.25 }}>
                        {formatarDataHora(item.ocorridoEm)}
                      </Typography>
                    </Box>
                  );
                })}
              </Stack>
            )}
          </Paper>
        </Stack>
      </Container>

      {/* Modal de Reprovação */}
      <Dialog
        open={modalReprovacaoAberto}
        onClose={() => !executandoAcao && setModalReprovacaoAberto(false)}
        maxWidth="xs"
        fullWidth
      >
        <DialogTitle>Reprovar Orçamento</DialogTitle>
        <DialogContent>
          <Stack spacing={1.5} sx={{ mt: 1 }}>
            <Typography variant="body2" color="text.secondary">
              Se desejar, informe o motivo da reprovação para que a assistência técnica possa registrar o atendimento.
            </Typography>
            <TextField
              label="Motivo da reprovação (opcional)"
              fullWidth
              multiline
              minRows={3}
              value={motivoReprovacao}
              onChange={(e) => setMotivoReprovacao(e.target.value.slice(0, LIMITE_MOTIVO_REPROVACAO))}
              slotProps={{ htmlInput: { maxLength: LIMITE_MOTIVO_REPROVACAO } }}
              helperText={`${motivoReprovacao.length}/${LIMITE_MOTIVO_REPROVACAO}`}
            />
          </Stack>
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2.5 }}>
          <Button
            color="inherit"
            disabled={executandoAcao}
            onClick={() => setModalReprovacaoAberto(false)}
          >
            Voltar
          </Button>
          <Button
            variant="contained"
            color="error"
            disabled={executandoAcao}
            onClick={handleConfirmarReprovacao}
          >
            {executandoAcao ? <CircularProgress size={18} color="inherit" /> : 'Confirmar Reprovação'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
