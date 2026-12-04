import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Autocomplete,
  Box,
  Button,
  Checkbox,
  CircularProgress,
  Divider,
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
import AddOutlined from '@mui/icons-material/AddOutlined';
import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined';
import SearchOutlined from '@mui/icons-material/SearchOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { aparelhoService } from '../services/aparelhoService';
import { celularService } from '../services/celularService';
import { clienteService } from '../services/clienteService';
import { ordemServicoService } from '../services/ordemServicoService';
import { TOKENS } from '../theme/temaCorporativo';

const ETAPAS = ['Selecionar Cliente', 'Selecionar Aparelho', 'Relato e Checklist'];

function FormAparelhoInline({ clienteId, possuiAparelhos, aoCadastrar, aoCancelar }) {
  const [erroForm, setErroForm] = useState('');
  const [opcoesCelular, setOpcoesCelular] = useState([]);
  const [carregandoCatalogo, setCarregandoCatalogo] = useState(false);
  const [celularSelecionado, setCelularSelecionado] = useState(null);
  const [buscaCatalogo, setBuscaCatalogo] = useState('');

  const {
    register,
    handleSubmit,
    setValue,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      celularId: null,
      marca: '',
      modelo: '',
      cor: '',
      imei: '',
      numeroSerie: '',
    },
  });

  const carregarCatalogo = useCallback(async (termo = '') => {
    setCarregandoCatalogo(true);
    try {
      const lista = await celularService.buscarCatalogo({ fabricante: termo, page: 0, size: 20 });
      setOpcoesCelular(lista);
    } catch {
      setOpcoesCelular([]);
    } finally {
      setCarregandoCatalogo(false);
    }
  }, []);

  useEffect(() => {
    const timer = setTimeout(() => {
      carregarCatalogo(buscaCatalogo);
    }, 250);
    return () => clearTimeout(timer);
  }, [buscaCatalogo, carregarCatalogo]);

  const aoSelecionarCelularCatalogo = (_, valor) => {
    setCelularSelecionado(valor);
    if (valor) {
      setValue('celularId', valor.id, { shouldValidate: true });
      setValue('marca', valor.fabricante || '', { shouldValidate: true });
      setValue('modelo', valor.modelo || '', { shouldValidate: true });
    } else {
      setValue('celularId', null);
    }
  };

  const aoSalvarAparelho = async (dados) => {
    setErroForm('');
    const payload = {
      clienteId,
      celularId: dados.celularId || null,
      marca: dados.marca.trim(),
      modelo: dados.modelo.trim(),
      cor: dados.cor?.trim() || null,
      imei: dados.imei?.trim() || null,
      numeroSerie: dados.numeroSerie?.trim() || null,
    };

    try {
      const criado = await aparelhoService.cadastrar(payload);
      aoCadastrar(criado);
    } catch (error) {
      const problema = extrairProblemaApi(error);
      if (problema.campos) {
        Object.entries(problema.campos).forEach(([campo, mensagem]) => {
          setError(campo, { type: 'server', message: String(mensagem) });
        });
      }
      setErroForm(problema.mensagem);
    }
  };

  return (
    <Paper
      variant="outlined"
      sx={{ p: 2.5, bgcolor: TOKENS.bgCanvas, borderColor: TOKENS.borderSubtle }}
    >
      <form onSubmit={handleSubmit(aoSalvarAparelho)} noValidate>
        <Stack spacing={2}>
          <Box>
            <Typography variant="subtitle1" fontWeight={600}>
              Cadastrar Novo Aparelho
            </Typography>
            <Typography variant="body2" color="text.secondary">
              {possuiAparelhos
                ? 'Cadastre outro aparelho para este cliente sem sair da abertura de OS.'
                : 'Este cliente ainda não possui aparelhos vinculados. Cadastre abaixo para prosseguir.'}
            </Typography>
          </Box>

          {erroForm && (
            <Alert severity="error" onClose={() => setErroForm('')}>
              {erroForm}
            </Alert>
          )}

          <Autocomplete
            options={opcoesCelular}
            value={celularSelecionado}
            loading={carregandoCatalogo}
            onChange={aoSelecionarCelularCatalogo}
            onInputChange={(_, novoValor, reason) => {
              if (reason === 'input') {
                setBuscaCatalogo(novoValor);
              }
            }}
            isOptionEqualToValue={(option, value) => option.id === value?.id}
            getOptionLabel={(option) =>
              option ? `${option.fabricante} ${option.modelo}`.trim() : ''
            }
            noOptionsText="Nenhum modelo encontrado no catálogo"
            loadingText="Buscando no catálogo..."
            renderInput={(params) => (
              <TextField
                {...params}
                size="small"
                label="Buscar no catálogo de celulares (opcional)"
                placeholder="Digite o fabricante (ex: Apple, Samsung)..."
                helperText="Selecionar um modelo preenche automaticamente marca e modelo"
              />
            )}
          />

          <Divider />

          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
            <TextField
              label="Marca"
              size="small"
              fullWidth
              required
              slotProps={{ inputLabel: { shrink: true } }}
              error={Boolean(errors.marca)}
              helperText={errors.marca?.message}
              {...register('marca', {
                validate: (v) => Boolean(v?.trim()) || 'Informe a marca do aparelho.',
              })}
            />
            <TextField
              label="Modelo"
              size="small"
              fullWidth
              required
              slotProps={{ inputLabel: { shrink: true } }}
              error={Boolean(errors.modelo)}
              helperText={errors.modelo?.message}
              {...register('modelo', {
                validate: (v) => Boolean(v?.trim()) || 'Informe o modelo do aparelho.',
              })}
            />
          </Stack>

          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
            <TextField
              label="Cor"
              size="small"
              fullWidth
              error={Boolean(errors.cor)}
              helperText={errors.cor?.message}
              {...register('cor')}
            />
            <TextField
              label="IMEI"
              size="small"
              fullWidth
              error={Boolean(errors.imei)}
              helperText={errors.imei?.message}
              {...register('imei')}
            />
            <TextField
              label="Número de Série"
              size="small"
              fullWidth
              error={Boolean(errors.numeroSerie)}
              helperText={errors.numeroSerie?.message}
              {...register('numeroSerie')}
            />
          </Stack>

          <Stack direction="row" justifyContent="flex-end" spacing={1.5}>
            {possuiAparelhos && (
              <Button variant="outlined" color="inherit" onClick={aoCancelar} disabled={isSubmitting}>
                Cancelar
              </Button>
            )}
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Salvar e Selecionar'}
            </Button>
          </Stack>
        </Stack>
      </form>
    </Paper>
  );
}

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
  const [exibirFormAparelho, setExibirFormAparelho] = useState(false);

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
    setExibirFormAparelho(false);
    try {
      const lista = await aparelhoService.listarPorCliente(clienteId);
      setAparelhos(lista);
      if (lista.length === 0) {
        setExibirFormAparelho(true);
      }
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
            <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={2}>
              <Typography variant="body2" color="text.secondary">
                Cliente selecionado: <strong>{clienteSelecionado?.nome}</strong>
              </Typography>
              {!carregandoAparelhos && !exibirFormAparelho && (
                <Button
                  variant="outlined"
                  size="small"
                  startIcon={<AddOutlined fontSize="small" />}
                  onClick={() => setExibirFormAparelho(true)}
                >
                  Novo Aparelho
                </Button>
              )}
            </Stack>

            {carregandoAparelhos ? (
              <Stack spacing={1.25}>
                {[0, 1].map((i) => (
                  <Skeleton key={i} variant="rounded" height={54} />
                ))}
              </Stack>
            ) : (
              <>
                {exibirFormAparelho && (
                  <FormAparelhoInline
                    clienteId={clienteSelecionado?.id}
                    possuiAparelhos={aparelhos.length > 0}
                    aoCancelar={() => setExibirFormAparelho(false)}
                    aoCadastrar={(novoAparelho) => {
                      setAparelhos((prev) => [novoAparelho, ...prev]);
                      setAparelhoSelecionado(novoAparelho);
                      setExibirFormAparelho(false);
                    }}
                  />
                )}

                {aparelhos.length > 0 && (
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
              </>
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
