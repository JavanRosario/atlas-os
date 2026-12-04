import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Divider,
  Drawer,
  IconButton,
  Paper,
  Rating,
  Skeleton,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import CloseOutlined from '@mui/icons-material/CloseOutlined';
import OpenInNewOutlined from '@mui/icons-material/OpenInNewOutlined';
import WhatsApp from '@mui/icons-material/WhatsApp';
import { extrairProblemaApi } from '../api/apiClient';
import { clienteService } from '../services/clienteService';
import { STATUS_OS_META } from '../pages/OrdensServicoPage';
import { TOKENS } from '../theme/temaCorporativo';
import { formatarMoedaExibicao } from '../utils/moeda';
import { montarUrlWhatsApp } from '../utils/whatsapp';

const formatarData = (iso) => {
  if (!iso) return '—';
  const d = new Date(iso);
  return Number.isNaN(d.getTime())
    ? '—'
    : new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short' }).format(d);
};

export function DrawerPerfilCliente360({ cliente, aberto, aoFechar, aoAtualizarCliente, aoNotificar }) {
  const navigate = useNavigate();
  const [perfil, setPerfil] = useState(null);
  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState('');

  const [nota, setNota] = useState(null);
  const [observacaoAvaliacao, setObservacaoAvaliacao] = useState('');
  const [salvandoAvaliacao, setSalvandoAvaliacao] = useState(false);

  const carregarPerfil = useCallback(async (clienteId) => {
    setCarregando(true);
    setErro('');
    try {
      const dados = await clienteService.buscarPerfil360(clienteId);
      setPerfil(dados);
      setNota(dados?.cliente?.avaliacaoGeral ?? null);
      setObservacaoAvaliacao(dados?.cliente?.observacaoAvaliacao || '');
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    if (aberto && cliente?.id) {
      carregarPerfil(cliente.id);
    }
  }, [aberto, cliente?.id, carregarPerfil]);

  const aoSalvarAvaliacao = async () => {
    if (!cliente?.id) return;
    setSalvandoAvaliacao(true);
    setErro('');
    try {
      const atualizado = await clienteService.atualizarAvaliacao(cliente.id, {
        avaliacaoGeral: nota || null,
        observacaoAvaliacao: observacaoAvaliacao.trim() || null,
      });
      setPerfil((anterior) => (anterior ? { ...anterior, cliente: atualizado } : anterior));
      aoAtualizarCliente?.(atualizado);
      aoNotificar?.('Avaliação do cliente salva com sucesso!');
    } catch (error) {
      setErro(extrairProblemaApi(error).mensagem);
    } finally {
      setSalvandoAvaliacao(false);
    }
  };

  const clienteAtual = perfil?.cliente || cliente;
  const urlWhatsApp = montarUrlWhatsApp(
    clienteAtual?.telefone,
    `Olá${clienteAtual?.nome ? `, ${clienteAtual.nome.split(' ')[0]}` : ''}! Tudo bem?`
  );

  const enderecoFormatado = clienteAtual?.endereco
    ? [
        [clienteAtual.endereco.logradouro, clienteAtual.endereco.numero].filter(Boolean).join(', '),
        clienteAtual.endereco.bairro,
        [clienteAtual.endereco.cidade, clienteAtual.endereco.uf].filter(Boolean).join('/'),
      ]
        .filter(Boolean)
        .join(' • ')
    : '';

  return (
    <Drawer
      anchor="right"
      open={aberto}
      onClose={aoFechar}
      slotProps={{
        paper: {
          sx: {
            width: { xs: '100vw', sm: 500 },
            maxWidth: '100vw',
            display: 'flex',
            flexDirection: 'column',
            overflow: 'hidden',
            boxSizing: 'border-box',
          },
        },
      }}
    >
      {/* Cabeçalho fixo */}
      <Box
        sx={{
          px: 3,
          py: 2.5,
          borderBottom: `1px solid ${TOKENS.borderSubtle}`,
          flexShrink: 0,
        }}
      >
        <Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={1.5}>
          <Box sx={{ minWidth: 0, flex: 1 }}>
            <Typography variant="h6" component="h2" fontWeight={700} sx={{ wordBreak: 'break-word' }}>
              {clienteAtual?.nome || 'Perfil 360° do Cliente'}
            </Typography>
            <Typography
              variant="body2"
              color="text.secondary"
              className="dado-tecnico"
              sx={{ mt: 0.25, wordBreak: 'break-word' }}
            >
              {clienteAtual?.telefone || 'Sem telefone'}
              {clienteAtual?.email ? ` • ${clienteAtual.email}` : ''}
            </Typography>
            {enderecoFormatado && (
              <Typography
                variant="caption"
                color="text.secondary"
                display="block"
                sx={{ mt: 0.5, wordBreak: 'break-word' }}
              >
                {enderecoFormatado}
              </Typography>
            )}
          </Box>
          <IconButton aria-label="Fechar perfil 360" onClick={aoFechar} size="small" sx={{ flexShrink: 0 }}>
            <CloseOutlined fontSize="small" />
          </IconButton>
        </Stack>

        {urlWhatsApp && (
          <Button
            component="a"
            href={urlWhatsApp}
            target="_blank"
            rel="noopener noreferrer"
            variant="outlined"
            color="success"
            size="small"
            startIcon={<WhatsApp fontSize="small" />}
            sx={{ mt: 1.5 }}
          >
            Conversar no WhatsApp
          </Button>
        )}
      </Box>

      {/* Corpo rolável sem cortes horizontais */}
      <Box sx={{ flex: 1, overflowY: 'auto', overflowX: 'hidden', px: 3, py: 2.5 }}>
        <Stack spacing={2.5}>
          {erro && <Alert severity="error">{erro}</Alert>}

          {carregando ? (
            <Stack spacing={2}>
              <Skeleton variant="rounded" height={86} />
              <Skeleton variant="rounded" height={140} />
              <Skeleton variant="rounded" height={180} />
            </Stack>
          ) : (
            <>
              {/* KPIs */}
              <Box
                sx={{
                  display: 'grid',
                  gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, minmax(0, 1fr))' },
                  gap: 1.5,
                }}
              >
                <Paper variant="outlined" sx={{ p: 1.5, bgcolor: TOKENS.bgCanvas, minWidth: 0 }}>
                  <Typography variant="caption" color="text.secondary" display="block">
                    Aparelhos cadastrados
                  </Typography>
                  <Typography variant="h6" fontWeight={700} className="dado-tecnico">
                    {perfil?.totalAparelhosCadastrados ?? 0}
                  </Typography>
                </Paper>

                <Paper variant="outlined" sx={{ p: 1.5, bgcolor: TOKENS.bgCanvas, minWidth: 0 }}>
                  <Typography variant="caption" color="text.secondary" display="block">
                    Reparos concluídos
                  </Typography>
                  <Typography variant="h6" fontWeight={700} className="dado-tecnico" color="success.main">
                    {perfil?.totalReparosConcluidos ?? 0} / {perfil?.totalOrdensServico ?? 0}
                  </Typography>
                </Paper>

                <Paper
                  variant="outlined"
                  sx={{ p: 1.5, bgcolor: TOKENS.bgCanvas, gridColumn: { xs: 'auto', sm: '1 / -1' }, minWidth: 0 }}
                >
                  <Typography variant="caption" color="text.secondary" display="block">
                    Valor total em reparos concluídos
                  </Typography>
                  <Typography variant="h6" fontWeight={700} className="dado-tecnico" color="primary.main">
                    {formatarMoedaExibicao(perfil?.valorTotalGasto ?? 0)}
                  </Typography>
                </Paper>
              </Box>

              <Divider />

              {/* Avaliação Geral Interna */}
              <Stack spacing={1.5}>
                <Typography variant="subtitle2" fontWeight={700}>
                  Avaliação Geral & Reputação Interna
                </Typography>
                <Stack direction="row" spacing={1.5} alignItems="center" flexWrap="wrap" useFlexGap>
                  <Rating
                    name="avaliacao-geral-cliente"
                    value={nota}
                    onChange={(_, novaNota) => setNota(novaNota)}
                  />
                  <Typography variant="caption" color="text.secondary">
                    {nota ? `${nota} de 5 estrelas` : 'Sem avaliação'}
                  </Typography>
                </Stack>
                <TextField
                  label="Observação interna da assistência"
                  placeholder="Ex.: Cliente pontual, prefere contato via WhatsApp..."
                  size="small"
                  fullWidth
                  multiline
                  minRows={2}
                  value={observacaoAvaliacao}
                  onChange={(e) => setObservacaoAvaliacao(e.target.value)}
                  slotProps={{ htmlInput: { maxLength: 500 } }}
                />
                <Button
                  variant="contained"
                  size="small"
                  disabled={salvandoAvaliacao}
                  onClick={aoSalvarAvaliacao}
                  sx={{ alignSelf: 'flex-start' }}
                >
                  {salvandoAvaliacao ? <CircularProgress size={16} color="inherit" /> : 'Salvar Avaliação'}
                </Button>
              </Stack>

              <Divider />

              {/* Histórico de OS */}
              <Stack spacing={1.25}>
                <Typography variant="subtitle2" fontWeight={700}>
                  Histórico de Ordens de Serviço ({perfil?.ordensServico?.length ?? 0})
                </Typography>
                {!perfil?.ordensServico?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    Nenhuma Ordem de Serviço registrada para este cliente até o momento.
                  </Typography>
                ) : (
                  perfil.ordensServico.map((item) => {
                    const meta = STATUS_OS_META[item.status] || { rotulo: item.status, cor: 'default' };
                    return (
                      <Paper
                        key={item.id}
                        variant="outlined"
                        sx={{
                          p: 1.5,
                          display: 'flex',
                          justifyContent: 'space-between',
                          alignItems: 'center',
                          gap: 1.5,
                          minWidth: 0,
                          '&:hover': { borderColor: TOKENS.accent },
                        }}
                      >
                        <Box sx={{ minWidth: 0, flex: 1 }}>
                          <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap>
                            <Typography variant="body2" fontWeight={700} className="dado-tecnico">
                              OS #{item.id}
                            </Typography>
                            <Chip label={meta.rotulo} size="small" color={meta.cor} variant="outlined" />
                          </Stack>
                          <Typography variant="body2" sx={{ mt: 0.5, wordBreak: 'break-word' }}>
                            {item.descricaoAparelho || 'Aparelho não informado'}
                          </Typography>
                          <Typography variant="caption" color="text.secondary" className="dado-tecnico">
                            {formatarData(item.criadoEm)} • {formatarMoedaExibicao(item.valorTotal ?? 0)}
                          </Typography>
                        </Box>
                        <IconButton
                          aria-label={`Abrir OS #${item.id}`}
                          size="small"
                          sx={{ flexShrink: 0 }}
                          onClick={() => {
                            aoFechar();
                            navigate(`/ordens-servico/${item.id}`);
                          }}
                        >
                          <OpenInNewOutlined fontSize="small" />
                        </IconButton>
                      </Paper>
                    );
                  })
                )}
              </Stack>
            </>
          )}
        </Stack>
      </Box>
    </Drawer>
  );
}
