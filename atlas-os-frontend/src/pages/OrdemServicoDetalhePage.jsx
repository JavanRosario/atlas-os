import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Controller, useForm } from 'react-hook-form';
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
import ContentCopyOutlined from '@mui/icons-material/ContentCopyOutlined';
import PictureAsPdfOutlined from '@mui/icons-material/PictureAsPdfOutlined';
import WhatsApp from '@mui/icons-material/WhatsApp';
import { ChecklistEntradaResumo } from '../components/ChecklistEntradaResumo';
import { extrairProblemaApi } from '../api/apiClient';
import { ordemServicoService } from '../services/ordemServicoService';
import { clienteService } from '../services/clienteService';
import { STATUS_OS_META } from './OrdensServicoPage';
import { TOKENS } from '../theme/temaCorporativo';
import { formatarMoedaExibicao, formatarMoedaInput, parsearMoedaParaNumero } from '../utils/moeda';
import {
  extrairDigitosTelefone,
  formatarTelefoneBr,
  montarMensagemOsWhatsApp,
  montarUrlWhatsApp,
  normalizarNumeroWhatsAppBr,
} from '../utils/whatsapp';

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
  const [erroOrcamento, setErroOrcamento] = useState('');
  const [modalConclusao, setModalConclusao] = useState(false);
  const [garantiaDias, setGarantiaDias] = useState('90');
  const [consultandoWhatsApp, setConsultandoWhatsApp] = useState(false);
  const [modalTelefoneWhatsApp, setModalTelefoneWhatsApp] = useState(false);
  const [clienteWhatsApp, setClienteWhatsApp] = useState(null);
  const [telefoneWhatsAppInput, setTelefoneWhatsAppInput] = useState('');
  const [erroTelefoneWhatsApp, setErroTelefoneWhatsApp] = useState('');
  const [salvandoTelefoneWhatsApp, setSalvandoTelefoneWhatsApp] = useState(false);

  const {
    control,
    register,
    handleSubmit,
    reset,
    watch,
    getValues,
    setError,
    trigger,
    formState: { errors },
  } = useForm({
    defaultValues: {
      laudoTecnico: '',
      valorMaoDeObra: formatarMoedaExibicao(0),
      valorDesconto: formatarMoedaExibicao(0),
    },
  });

  const valorMaoDeObraAtual = parsearMoedaParaNumero(watch('valorMaoDeObra'));
  const valorDescontoAtual = parsearMoedaParaNumero(watch('valorDesconto'));
  const totalLiquidoOrcamento = Number((valorMaoDeObraAtual - valorDescontoAtual).toFixed(2));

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

  const atualizarOsSilenciosamente = useCallback(async () => {
    try {
      const detalhe = await ordemServicoService.buscarDetalhe(id);
      setOs((anterior) => {
        if (anterior && detalhe && anterior.status !== detalhe.status) {
          const metaNovo = STATUS_OS_META[detalhe.status] || { rotulo: detalhe.status };
          const mensagem =
            detalhe.status === 'APROVADA'
              ? 'Orçamento aprovado pelo cliente! Status atualizado automaticamente.'
              : detalhe.status === 'CANCELADA'
                ? 'Orçamento reprovado pelo cliente. Status atualizado automaticamente.'
                : `Status da OS atualizado automaticamente para ${metaNovo.rotulo}.`;
          setSnackbar({
            aberto: true,
            mensagem,
            severidade: detalhe.status === 'APROVADA' ? 'success' : detalhe.status === 'CANCELADA' ? 'warning' : 'info',
          });
        }
        return detalhe;
      });
    } catch {
      // Falha silenciosa em polling/foco para não interromper a operação atual
    }
  }, [id]);

  useEffect(() => {
    carregarOs();
  }, [carregarOs]);

  useEffect(() => {
    if (!os?.id) return undefined;

    const aoRetomarFoco = () => {
      if (document.visibilityState === 'visible') {
        atualizarOsSilenciosamente();
      }
    };

    window.addEventListener('focus', aoRetomarFoco);
    document.addEventListener('visibilitychange', aoRetomarFoco);

    let intervaloId = null;
    if (os.status === 'AGUARDANDO_APROVACAO') {
      intervaloId = window.setInterval(() => {
        if (document.visibilityState === 'visible') {
          atualizarOsSilenciosamente();
        }
      }, 10000);
    }

    return () => {
      window.removeEventListener('focus', aoRetomarFoco);
      document.removeEventListener('visibilitychange', aoRetomarFoco);
      if (intervaloId) {
        window.clearInterval(intervaloId);
      }
    };
  }, [os?.id, os?.status, atualizarOsSilenciosamente]);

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
    setExecutandoAcao(true);
    setErroOrcamento('');
    setErro('');
    try {
      const atualizada = await ordemServicoService.registrarOrcamento(os.id, {
        laudoTecnico: dados.laudoTecnico.trim(),
        valorMaoDeObra: parsearMoedaParaNumero(dados.valorMaoDeObra),
        valorDesconto: parsearMoedaParaNumero(dados.valorDesconto),
      });
      setOs(atualizada);
      setSnackbar({
        aberto: true,
        mensagem: 'Orçamento registrado e enviado para aprovação!',
        severidade: 'success',
      });
      setModalOrcamento(false);
    } catch (error) {
      const problema = extrairProblemaApi(error);
      setErroOrcamento(problema.mensagem);
      if (problema.campos) {
        Object.entries(problema.campos).forEach(([campo, mensagem]) => {
          if (['laudoTecnico', 'valorMaoDeObra', 'valorDesconto'].includes(campo)) {
            setError(campo, { type: 'server', message: String(mensagem) });
          }
        });
      }
    } finally {
      setExecutandoAcao(false);
    }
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

  const obterLinkAcompanhamento = () =>
    os?.codigoPublico ? `${window.location.origin}/acompanhar/${os.codigoPublico}` : '';

  const copiarLinkAcompanhamento = async () => {
    const link = obterLinkAcompanhamento();
    if (!link) return;
    try {
      if (navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(link);
      } else {
        throw new Error('Clipboard indisponível');
      }
      setSnackbar({
        aberto: true,
        mensagem: 'Link de acompanhamento copiado!',
        severidade: 'success',
      });
    } catch {
      setSnackbar({
        aberto: true,
        mensagem: `Copie o link: ${link}`,
        severidade: 'info',
      });
    }
  };

  const abrirWhatsAppComTelefone = (telefone) => {
    const link = obterLinkAcompanhamento();
    if (!link) return;
    const mensagem = montarMensagemOsWhatsApp(os, link);
    const url = montarUrlWhatsApp(telefone, mensagem);
    if (!url) return;
    window.open(url, '_blank', 'noopener,noreferrer');
  };

  const iniciarEnvioWhatsApp = async () => {
    const link = obterLinkAcompanhamento();
    if (!link) return;
    setErro('');
    setConsultandoWhatsApp(true);
    try {
      let cliente = null;
      if (os.clienteId) {
        cliente = await clienteService.buscarPorId(os.clienteId);
      }
      const telefoneEncontrado = cliente?.telefone || os.telefoneCliente || '';
      if (normalizarNumeroWhatsAppBr(telefoneEncontrado)) {
        abrirWhatsAppComTelefone(telefoneEncontrado);
        return;
      }

      setClienteWhatsApp(
        cliente || {
          id: os.clienteId,
          nome: os.nomeCliente || '',
          cpfCnpj: '',
          email: '',
          observacoes: '',
        }
      );
      setTelefoneWhatsAppInput('');
      setErroTelefoneWhatsApp('');
      setModalTelefoneWhatsApp(true);
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    } finally {
      setConsultandoWhatsApp(false);
    }
  };

  const aoSalvarTelefoneEEnviarWhatsApp = async (evento) => {
    evento.preventDefault();
    const digitos = extrairDigitosTelefone(telefoneWhatsAppInput);
    if (digitos.length < 10 || digitos.length > 11) {
      setErroTelefoneWhatsApp('Informe um telefone válido com DDD (10 ou 11 dígitos).');
      return;
    }
    if (!clienteWhatsApp?.id) {
      setErroTelefoneWhatsApp('Cliente não vinculado a esta OS.');
      return;
    }

    setSalvandoTelefoneWhatsApp(true);
    setErroTelefoneWhatsApp('');
    try {
      const telefoneFormatado = formatarTelefoneBr(telefoneWhatsAppInput);
      const atualizado = await clienteService.atualizar(clienteWhatsApp.id, {
        nome: clienteWhatsApp.nome,
        cpfCnpj: clienteWhatsApp.cpfCnpj || '',
        telefone: telefoneFormatado,
        email: clienteWhatsApp.email || '',
        observacoes: clienteWhatsApp.observacoes || '',
        endereco: clienteWhatsApp.endereco || null,
      });
      const telefoneSalvo = atualizado?.telefone || telefoneFormatado;
      setOs((anterior) => (anterior ? { ...anterior, telefoneCliente: telefoneSalvo } : anterior));
      setModalTelefoneWhatsApp(false);
      setSnackbar({
        aberto: true,
        mensagem: 'Telefone salvo! Abrindo conversa no WhatsApp...',
        severidade: 'success',
      });
      abrirWhatsAppComTelefone(telefoneSalvo);
    } catch (error) {
      setErroTelefoneWhatsApp(extrairProblemaApi(error).mensagem);
    } finally {
      setSalvandoTelefoneWhatsApp(false);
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

        <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
          {os.codigoPublico && (
            <>
              <Button
                variant="outlined"
                size="small"
                startIcon={<ContentCopyOutlined fontSize="small" />}
                onClick={copiarLinkAcompanhamento}
              >
                Link de Acompanhamento
              </Button>
              <Button
                variant="outlined"
                color="success"
                size="small"
                disabled={consultandoWhatsApp}
                startIcon={consultandoWhatsApp ? <CircularProgress size={14} color="inherit" /> : <WhatsApp fontSize="small" />}
                onClick={iniciarEnvioWhatsApp}
              >
                Enviar no WhatsApp
              </Button>
            </>
          )}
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
              setErroOrcamento('');
              reset({
                laudoTecnico: os.laudoTecnico || '',
                valorMaoDeObra: formatarMoedaExibicao(os.valorMaoDeObra || 0),
                valorDesconto: formatarMoedaExibicao(os.valorDesconto || 0),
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
              <ChecklistEntradaResumo checklist={os.checklistEntrada} />
            </Stack>

            <Divider sx={{ my: 2.5 }} />

            <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 2 }}>
              <Box>
                <Typography variant="caption" color="text.secondary">Mão de obra</Typography>
                <Typography className="dado-tecnico">{formatarMoedaExibicao(os.valorMaoDeObra)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Peças</Typography>
                <Typography className="dado-tecnico">{formatarMoedaExibicao(os.valorPecas)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Desconto</Typography>
                <Typography className="dado-tecnico">{formatarMoedaExibicao(os.valorDesconto)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Total</Typography>
                <Typography className="dado-tecnico" sx={{ fontWeight: 700, color: TOKENS.accent }}>
                  {formatarMoedaExibicao(os.valorTotal)}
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
      <Dialog
        open={modalOrcamento}
        onClose={() => {
          setErroOrcamento('');
          setModalOrcamento(false);
        }}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle>Registrar Laudo e Orçamento</DialogTitle>
        <form onSubmit={handleSubmit(aoSalvarOrcamento)} noValidate>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              {erroOrcamento && (
                <Alert severity="error" onClose={() => setErroOrcamento('')}>
                  {erroOrcamento}
                </Alert>
              )}
              <TextField
                label="Laudo Técnico"
                fullWidth
                multiline
                minRows={3}
                error={Boolean(errors.laudoTecnico)}
                helperText={errors.laudoTecnico?.message}
                {...register('laudoTecnico', {
                  validate: (valor) => {
                    const textoLimpo = (valor || '').trim();
                    if (!textoLimpo) return 'Informe o laudo técnico.';
                    if (textoLimpo.length < 3) return 'Informe ao menos 3 caracteres no laudo técnico.';
                    return true;
                  },
                })}
              />
              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <Controller
                  name="valorMaoDeObra"
                  control={control}
                  rules={{
                    validate: (valor) => {
                      const numero = parsearMoedaParaNumero(valor);
                      if (numero < 0) return 'O valor da mão de obra não pode ser negativo.';
                      if (numero <= 0) return 'Informe um valor da mão de obra maior que R$ 0,00.';
                      return true;
                    },
                  }}
                  render={({ field }) => (
                    <TextField
                      label="Valor da Mão de Obra"
                      fullWidth
                      value={field.value}
                      onChange={(e) => {
                        field.onChange(formatarMoedaInput(e.target.value));
                        if (errors.valorDesconto) {
                          trigger('valorDesconto');
                        }
                      }}
                      onBlur={field.onBlur}
                      inputRef={field.ref}
                      slotProps={{ htmlInput: { inputMode: 'numeric' } }}
                      error={Boolean(errors.valorMaoDeObra)}
                      helperText={errors.valorMaoDeObra?.message}
                    />
                  )}
                />
                <Controller
                  name="valorDesconto"
                  control={control}
                  rules={{
                    validate: (valor) => {
                      const desconto = parsearMoedaParaNumero(valor);
                      if (desconto < 0) return 'O desconto não pode ser negativo.';
                      const maoDeObra = parsearMoedaParaNumero(getValues('valorMaoDeObra'));
                      if (desconto > maoDeObra) {
                        return 'O desconto não pode ser maior que o valor da mão de obra.';
                      }
                      return true;
                    },
                  }}
                  render={({ field }) => (
                    <TextField
                      label="Desconto"
                      fullWidth
                      value={field.value}
                      onChange={(e) => field.onChange(formatarMoedaInput(e.target.value))}
                      onBlur={field.onBlur}
                      inputRef={field.ref}
                      slotProps={{ htmlInput: { inputMode: 'numeric' } }}
                      error={Boolean(errors.valorDesconto)}
                      helperText={errors.valorDesconto?.message}
                    />
                  )}
                />
              </Stack>

              <Box
                sx={{
                  p: 2,
                  borderRadius: 1.5,
                  bgcolor: TOKENS.bgCanvas,
                  border: `1px solid ${TOKENS.borderSubtle}`,
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  gap: 2,
                }}
              >
                <Typography variant="body2" color="text.secondary" fontWeight={600}>
                  Total Líquido do Orçamento
                </Typography>
                <Typography
                  className="dado-tecnico"
                  data-testid="total-liquido-orcamento"
                  sx={{
                    fontFamily: TOKENS.fontMono,
                    fontWeight: 700,
                    fontSize: '1.05rem',
                    color: totalLiquidoOrcamento < 0 ? TOKENS.danger : TOKENS.accent,
                  }}
                >
                  {formatarMoedaExibicao(totalLiquidoOrcamento)}
                </Typography>
              </Box>
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button
              onClick={() => {
                setErroOrcamento('');
                setModalOrcamento(false);
              }}
              color="inherit"
            >
              Cancelar
            </Button>
            <Button type="submit" variant="contained" disabled={executandoAcao}>
              {executandoAcao ? <CircularProgress size={18} color="inherit" /> : 'Salvar Orçamento'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      {/* Modal Telefone WhatsApp (PORTAL-04) */}
      <Dialog
        open={modalTelefoneWhatsApp}
        onClose={() => !salvandoTelefoneWhatsApp && setModalTelefoneWhatsApp(false)}
        maxWidth="xs"
        fullWidth
      >
        <DialogTitle>Cadastrar Telefone do Cliente</DialogTitle>
        <form onSubmit={aoSalvarTelefoneEEnviarWhatsApp} noValidate>
          <DialogContent>
            <Stack spacing={2} sx={{ mt: 0.5 }}>
              <Typography variant="body2" color="text.secondary">
                <strong>{clienteWhatsApp?.nome || os.nomeCliente}</strong> ainda não possui um WhatsApp cadastrado.
                Informe o número abaixo para salvar no cadastro e abrir a conversa automaticamente.
              </Typography>
              {erroTelefoneWhatsApp && <Alert severity="error">{erroTelefoneWhatsApp}</Alert>}
              <TextField
                label="WhatsApp / Telefone com DDD"
                placeholder="(11) 99999-9999"
                fullWidth
                autoFocus
                value={telefoneWhatsAppInput}
                onChange={(e) => {
                  setTelefoneWhatsAppInput(formatarTelefoneBr(e.target.value));
                  if (erroTelefoneWhatsApp) setErroTelefoneWhatsApp('');
                }}
                slotProps={{ htmlInput: { inputMode: 'tel', maxLength: 15 } }}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button
              onClick={() => setModalTelefoneWhatsApp(false)}
              color="inherit"
              disabled={salvandoTelefoneWhatsApp}
            >
              Cancelar
            </Button>
            <Button
              type="submit"
              variant="contained"
              color="success"
              disabled={salvandoTelefoneWhatsApp}
              startIcon={salvandoTelefoneWhatsApp ? <CircularProgress size={16} color="inherit" /> : <WhatsApp fontSize="small" />}
            >
              Salvar e Enviar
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
