import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Box,
  Button,
  Checkbox,
  CircularProgress,
  FormControlLabel,
  InputAdornment,
  Paper,
  Radio,
  Skeleton,
  Stack,
  Step,
  StepLabel,
  Stepper,
  TextField,
  Typography,
} from '@mui/material';
import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined';
import SearchOutlined from '@mui/icons-material/SearchOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { aparelhoService } from '../services/aparelhoService';
import { clienteService } from '../services/clienteService';
import { ordemServicoService } from '../services/ordemServicoService';
import { TOKENS } from '../theme/temaCorporativo';

const ETAPAS = ['Selecionar Cliente', 'Selecionar Aparelho', 'Relato e Checklist'];

export function NovaOrdemServicoPage() {
  const navigate = useNavigate();

  const [etapaAtiva, setEtapaAtiva] = useState(0);
  const [erroGeral, setErroGeral] = useState('');

  // Etapa 1 — Cliente
  const [buscaCliente, setBuscaCliente] = useState('');
  const [clientes, setClientes] = useState([]);
  const [carregandoClientes, setCarregandoClientes] = useState(true);
  const [clienteSelecionado, setClienteSelecionado] = useState(null);

  // Etapa 2 — Aparelho
  const [aparelhos, setAparelhos] = useState([]);
  const [carregandoAparelhos, setCarregandoAparelhos] = useState(false);
  const [aparelhoSelecionado, setAparelhoSelecionado] = useState(null);

  // Etapa 3 — Checklist + Relato
  const [checklist, setChecklist] = useState({
    liga: true,
    telaQuebrada: false,
    carregadorIncluso: false,
    chipIncluso: false,
  });

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      relatoCliente: '',
      observacoesChecklist: '',
      previstaEntregaEm: '',
    },
  });

  const carregarClientes = useCallback(async (termo) => {
    setCarregandoClientes(true);
    setErroGeral('');
    try {
      const resp = await clienteService.listar({ termo, page: 0, size: 15 });
      setClientes(resp.content);
    } catch (error) {
      setErroGeral(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregandoClientes(false);
    }
  }, []);

  useEffect(() => {
    carregarClientes(buscaCliente);
  }, [buscaCliente, carregarClientes]);

  const carregarAparelhos = useCallback(async (clienteId) => {
    setCarregandoAparelhos(true);
    setErroGeral('');
    try {
      const lista = await aparelhoService.listarPorCliente(clienteId);
      setAparelhos(lista);
    } catch (error) {
      setErroGeral(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregandoAparelhos(false);
    }
  }, []);

  const avancarParaAparelhos = () => {
    if (!clienteSelecionado) return;
    setAparelhoSelecionado(null);
    carregarAparelhos(clienteSelecionado.id);
    setEtapaAtiva(1);
  };

  const avancarParaChecklist = () => {
    if (!aparelhoSelecionado) return;
    setEtapaAtiva(2);
  };

  const aoEmitir = async (dados) => {
    setErroGeral('');
    const payload = {
      clienteId: clienteSelecionado.id,
      aparelhoId: aparelhoSelecionado.id,
      tecnicoId: null,
      relatoCliente: dados.relatoCliente.trim(),
      checklistEntrada: {
        ...checklist,
        observacoesChecklist: dados.observacoesChecklist?.trim() || null,
      },
      previstaEntregaEm: dados.previstaEntregaEm
        ? new Date(`${dados.previstaEntregaEm}T18:00:00Z`).toISOString()
        : null,
    };

    try {
      const osCriada = await ordemServicoService.emitir(payload);
      navigate(`/ordens-servico/${osCriada.id}`, { replace: true });
    } catch (error) {
      const problema = extrairProblemaApi(error);
      if (problema.campos) {
        Object.entries(problema.campos).forEach(([campo, mensagem]) => {
          setError(campo, { type: 'server', message: String(mensagem) });
        });
      }
      setErroGeral(problema.mensagem);
    }
  };

  return (
    <Stack spacing={3} sx={{ maxWidth: 860 }}>
      <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={2}>
        <Box>
          <Typography className="dado-tecnico" sx={{ color: TOKENS.accent, fontWeight: 600 }}>
            NOVA ORDEM DE SERVIÇO
          </Typography>
          <Typography variant="h5" component="h1">
            Abertura de OS e Checklist de Entrada
          </Typography>
        </Box>
        <Button
          variant="outlined"
          color="inherit"
          startIcon={<ArrowBackOutlined fontSize="small" />}
          onClick={() => navigate('/ordens-servico')}
        >
          Voltar à fila
        </Button>
      </Stack>

      <Paper variant="outlined" sx={{ p: 3 }}>
        <Stepper activeStep={etapaAtiva} sx={{ mb: 4 }}>
          {ETAPAS.map((label) => (
            <Step key={label}>
              <StepLabel>{label}</StepLabel>
            </Step>
          ))}
        </Stepper>

        {erroGeral && (
          <Alert severity="error" sx={{ mb: 3 }} onClose={() => setErroGeral('')}>
            {erroGeral}
          </Alert>
        )}

        {etapaAtiva === 0 && (
          <Stack spacing={2.5}>
            <TextField
              placeholder="Buscar cliente por nome, CPF/CNPJ ou telefone..."
              size="small"
              value={buscaCliente}
              onChange={(e) => setBuscaCliente(e.target.value)}
              slotProps={{
                input: {
                  startAdornment: (
                    <InputAdornment position="start">
                      <SearchOutlined fontSize="small" color="action" />
                    </InputAdornment>
                  ),
                },
              }}
            />

            {carregandoClientes ? (
              <Stack spacing={1.25}>
                {[0, 1, 2].map((i) => (
                  <Skeleton key={i} variant="rounded" height={54} />
                ))}
              </Stack>
            ) : clientes.length === 0 ? (
              <Alert severity="info">
                Nenhum cliente encontrado. Cadastre o cliente primeiro na aba Clientes.
              </Alert>
            ) : (
              <Stack spacing={1}>
                {clientes.map((c) => {
                  const selecionado = clienteSelecionado?.id === c.id;
                  return (
                    <Paper
                      key={c.id}
                      variant="outlined"
                      onClick={() => setClienteSelecionado(c)}
                      sx={{
                        p: 1.5,
                        cursor: 'pointer',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        borderColor: selecionado ? TOKENS.accent : TOKENS.borderSubtle,
                        bgcolor: selecionado ? TOKENS.accentSoft : TOKENS.bgSurface,
                      }}
                    >
                      <Stack direction="row" spacing={1.5} alignItems="center">
                        <Radio checked={selecionado} size="small" />
                        <Box>
                          <Typography variant="body2" fontWeight={600}>
                            {c.nome}
                          </Typography>
                          <Typography className="dado-tecnico" color="text.secondary">
                            {c.telefone} {c.cpfCnpj ? `• ${c.cpfCnpj}` : ''}
                          </Typography>
                        </Box>
                      </Stack>
                    </Paper>
                  );
                })}
              </Stack>
            )}

            <Stack direction="row" justifyContent="flex-end">
              <Button variant="contained" disabled={!clienteSelecionado} onClick={avancarParaAparelhos}>
                Próximo: Aparelho
              </Button>
            </Stack>
          </Stack>
        )}

        {etapaAtiva === 1 && (
          <Stack spacing={2.5}>
            <Typography variant="body2" color="text.secondary">
              Cliente selecionado: <strong>{clienteSelecionado?.nome}</strong>
            </Typography>

            {carregandoAparelhos ? (
              <Stack spacing={1.25}>
                {[0, 1].map((i) => (
                  <Skeleton key={i} variant="rounded" height={54} />
                ))}
              </Stack>
            ) : aparelhos.length === 0 ? (
              <Alert severity="warning">
                Este cliente ainda não possui aparelhos cadastrados. Vincule um aparelho na tela de Clientes.
              </Alert>
            ) : (
              <Stack spacing={1}>
                {aparelhos.map((a) => {
                  const selecionado = aparelhoSelecionado?.id === a.id;
                  return (
                    <Paper
                      key={a.id}
                      variant="outlined"
                      onClick={() => setAparelhoSelecionado(a)}
                      sx={{
                        p: 1.5,
                        cursor: 'pointer',
                        display: 'flex',
                        alignItems: 'center',
                        borderColor: selecionado ? TOKENS.accent : TOKENS.borderSubtle,
                        bgcolor: selecionado ? TOKENS.accentSoft : TOKENS.bgSurface,
                      }}
                    >
                      <Stack direction="row" spacing={1.5} alignItems="center">
                        <Radio checked={selecionado} size="small" />
                        <Box>
                          <Typography variant="body2" fontWeight={600}>
                            {a.marca} {a.modelo}
                          </Typography>
                          <Typography className="dado-tecnico" color="text.secondary">
                            IMEI: {a.imei || '—'} {a.cor ? `• ${a.cor}` : ''}
                          </Typography>
                        </Box>
                      </Stack>
                    </Paper>
                  );
                })}
              </Stack>
            )}

            <Stack direction="row" justifyContent="space-between">
              <Button variant="outlined" color="inherit" onClick={() => setEtapaAtiva(0)}>
                Voltar
              </Button>
              <Button variant="contained" disabled={!aparelhoSelecionado} onClick={avancarParaChecklist}>
                Próximo: Checklist
              </Button>
            </Stack>
          </Stack>
        )}

        {etapaAtiva === 2 && (
          <form onSubmit={handleSubmit(aoEmitir)} noValidate>
            <Stack spacing={2.5}>
              <Typography variant="body2" color="text.secondary">
                <strong>{clienteSelecionado?.nome}</strong> — {aparelhoSelecionado?.marca}{' '}
                {aparelhoSelecionado?.modelo}
              </Typography>

              <TextField
                label="Relato do cliente"
                placeholder="Descreva o defeito relatado no balcão..."
                fullWidth
                multiline
                minRows={3}
                error={Boolean(errors.relatoCliente)}
                helperText={errors.relatoCliente?.message}
                {...register('relatoCliente', { required: 'Descreva o relato do cliente.' })}
              />

              <Paper variant="outlined" sx={{ p: 2, bgcolor: TOKENS.bgCanvas }}>
                <Typography
                  sx={{
                    fontSize: '0.72rem',
                    fontWeight: 600,
                    letterSpacing: '0.05em',
                    textTransform: 'uppercase',
                    color: TOKENS.fgMuted,
                    mb: 1,
                  }}
                >
                  Checklist físico de entrada
                </Typography>
                <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 0.5 }}>
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={checklist.liga}
                        onChange={(e) => setChecklist((p) => ({ ...p, liga: e.target.checked }))}
                      />
                    }
                    label="Aparelho liga"
                  />
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={checklist.telaQuebrada}
                        onChange={(e) => setChecklist((p) => ({ ...p, telaQuebrada: e.target.checked }))}
                      />
                    }
                    label="Tela quebrada / trincada"
                  />
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={checklist.carregadorIncluso}
                        onChange={(e) => setChecklist((p) => ({ ...p, carregadorIncluso: e.target.checked }))}
                      />
                    }
                    label="Carregador incluso"
                  />
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={checklist.chipIncluso}
                        onChange={(e) => setChecklist((p) => ({ ...p, chipIncluso: e.target.checked }))}
                      />
                    }
                    label="Chip SIM incluso"
                  />
                </Box>
              </Paper>

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="Observações do checklist (opcional)"
                  fullWidth
                  error={Boolean(errors.observacoesChecklist)}
                  helperText={errors.observacoesChecklist?.message}
                  {...register('observacoesChecklist')}
                />
                <TextField
                  label="Previsão de entrega (opcional)"
                  type="date"
                  slotProps={{ inputLabel: { shrink: true } }}
                  sx={{ minWidth: 210 }}
                  {...register('previstaEntregaEm')}
                />
              </Stack>

              <Stack direction="row" justifyContent="space-between">
                <Button variant="outlined" color="inherit" onClick={() => setEtapaAtiva(1)}>
                  Voltar
                </Button>
                <Button type="submit" variant="contained" disabled={isSubmitting}>
                  {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Emitir Ordem de Serviço'}
                </Button>
              </Stack>
            </Stack>
          </form>
        )}
      </Paper>
    </Stack>
  );
}
