import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import {
  Alert,
  Autocomplete,
  Box,
  Button,
  Chip,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  IconButton,
  Paper,
  Skeleton,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import AddOutlined from '@mui/icons-material/AddOutlined';
import EditOutlined from '@mui/icons-material/EditOutlined';
import OpenInNewOutlined from '@mui/icons-material/OpenInNewOutlined';
import ShieldOutlined from '@mui/icons-material/ShieldOutlined';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { aparelhoService } from '../services/aparelhoService';
import { celularService } from '../services/celularService';
import { normalizarImei, validarImeiLuhn } from '../utils/imei';

export function ModalAparelhosCliente({ cliente, aberto, aoFechar, aoNotificar }) {
  const [aparelhos, setAparelhos] = useState([]);
  const [carregandoLista, setCarregandoLista] = useState(false);
  const [erroLista, setErroLista] = useState('');

  const [exibindoForm, setExibindoForm] = useState(false);
  const [editando, setEditando] = useState(null);
  const [erroForm, setErroForm] = useState('');

  const [opcoesCelular, setOpcoesCelular] = useState([]);
  const [carregandoCatalogo, setCarregandoCatalogo] = useState(false);
  const [celularSelecionado, setCelularSelecionado] = useState(null);
  const [buscaCatalogo, setBuscaCatalogo] = useState('');
  const [validandoImei, setValidandoImei] = useState(false);
  const [resultadoImei, setResultadoImei] = useState(null);

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    getValues,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      celularId: null,
      marca: '',
      modelo: '',
      imei: '',
      numeroSerie: '',
      cor: '',
      observacoes: '',
    },
  });

  const carregarAparelhos = useCallback(async () => {
    if (!cliente?.id) return;
    setCarregandoLista(true);
    setErroLista('');
    try {
      const lista = await aparelhoService.listarPorCliente(cliente.id);
      setAparelhos(lista);
    } catch (error) {
      setErroLista(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregandoLista(false);
    }
  }, [cliente?.id]);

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
    if (aberto && cliente?.id) {
      carregarAparelhos();
      setExibindoForm(false);
      setEditando(null);
      setErroForm('');
    }
  }, [aberto, cliente?.id, carregarAparelhos]);

  useEffect(() => {
    if (!exibindoForm) return;
    const timer = setTimeout(() => {
      carregarCatalogo(buscaCatalogo);
    }, 250);
    return () => clearTimeout(timer);
  }, [exibindoForm, buscaCatalogo, carregarCatalogo]);

  const abrirNovoAparelho = () => {
    setEditando(null);
    setErroForm('');
    setResultadoImei(null);
    setCelularSelecionado(null);
    setBuscaCatalogo('');
    reset({
      celularId: null,
      marca: '',
      modelo: '',
      imei: '',
      numeroSerie: '',
      cor: '',
      observacoes: '',
    });
    setExibindoForm(true);
  };

  const abrirEdicaoAparelho = (aparelho) => {
    setEditando(aparelho);
    setErroForm('');
    setResultadoImei(null);
    setCelularSelecionado(
      aparelho.celularId
        ? { id: aparelho.celularId, fabricante: aparelho.marca, modelo: aparelho.modelo }
        : null
    );
    setBuscaCatalogo('');
    reset({
      celularId: aparelho.celularId ?? null,
      marca: aparelho.marca || '',
      modelo: aparelho.modelo || '',
      imei: aparelho.imei || '',
      numeroSerie: aparelho.numeroSerie || '',
      cor: aparelho.cor || '',
      observacoes: aparelho.observacoes || '',
    });
    setExibindoForm(true);
  };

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

  const verificarSituacaoImei = async () => {
    const imeiAtual = normalizarImei(getValues('imei'));
    if (!imeiAtual) {
      setError('imei', { type: 'manual', message: 'Informe um IMEI de 15 dígitos para verificar.' });
      return;
    }
    if (!validarImeiLuhn(imeiAtual)) {
      setError('imei', { type: 'manual', message: 'IMEI inválido pelo algoritmo de Luhn (15 dígitos).' });
      setResultadoImei(null);
      return;
    }
    setValidandoImei(true);
    setResultadoImei(null);
    try {
      const resultado = await aparelhoService.validarImei(imeiAtual);
      setResultadoImei(resultado);
    } catch (error) {
      setErroForm(extrairProblemaApi(error).mensagem);
    } finally {
      setValidandoImei(false);
    }
  };

  const aoSalvarAparelho = async (dados) => {
    setErroForm('');
    const payload = {
      clienteId: cliente.id,
      celularId: dados.celularId || null,
      marca: dados.marca?.trim() || null,
      modelo: dados.modelo?.trim() || null,
      imei: dados.imei?.trim() || null,
      numeroSerie: dados.numeroSerie?.trim() || null,
      cor: dados.cor?.trim() || null,
      observacoes: dados.observacoes?.trim() || null,
    };

    try {
      if (editando) {
        const atualizado = await aparelhoService.atualizar(editando.id, payload);
        setAparelhos((prev) => prev.map((a) => (a.id === atualizado.id ? atualizado : a)));
        aoNotificar?.('Aparelho atualizado com sucesso!');
      } else {
        const criado = await aparelhoService.cadastrar(payload);
        setAparelhos((prev) => [criado, ...prev]);
        aoNotificar?.('Aparelho cadastrado com sucesso!');
      }
      setExibindoForm(false);
      setEditando(null);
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
    <Dialog open={aberto} onClose={aoFechar} maxWidth="md" fullWidth>
      <DialogTitle>
        <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={2}>
          <Stack direction="row" spacing={1} alignItems="center">
            <SmartphoneOutlined color="primary" />
            <Box>
              <Typography variant="h6">Aparelhos do Cliente</Typography>
              <Typography variant="body2" color="text.secondary">
                {cliente?.nome} {cliente?.telefone ? `• ${cliente.telefone}` : ''}
              </Typography>
            </Box>
          </Stack>
          {!exibindoForm && (
            <Button variant="contained" size="small" startIcon={<AddOutlined />} onClick={abrirNovoAparelho}>
              Novo Aparelho
            </Button>
          )}
        </Stack>
      </DialogTitle>

      <DialogContent dividers>
        {exibindoForm ? (
          <form id="form-aparelho" onSubmit={handleSubmit(aoSalvarAparelho)} noValidate>
            <Stack spacing={2.5} sx={{ pt: 1 }}>
              <Typography variant="subtitle1" fontWeight={600}>
                {editando ? 'Editar Aparelho' : 'Cadastrar Aparelho'}
              </Typography>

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
                  fullWidth
                  slotProps={{ inputLabel: { shrink: true } }}
                  error={Boolean(errors.marca)}
                  helperText={errors.marca?.message}
                  {...register('marca', {
                    validate: (v) =>
                      Boolean(celularSelecionado || v?.trim()) || 'Informe a marca ou selecione um celular do catálogo.',
                  })}
                />
                <TextField
                  label="Modelo"
                  fullWidth
                  slotProps={{ inputLabel: { shrink: true } }}
                  error={Boolean(errors.modelo)}
                  helperText={errors.modelo?.message}
                  {...register('modelo', {
                    validate: (v) =>
                      Boolean(celularSelecionado || v?.trim()) || 'Informe o modelo ou selecione um celular do catálogo.',
                  })}
                />
              </Stack>

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} alignItems={{ sm: 'flex-start' }}>
                <TextField
                  label="IMEI"
                  placeholder="15 dígitos numéricos"
                  fullWidth
                  error={Boolean(errors.imei)}
                  helperText={errors.imei?.message || 'Validado automaticamente pelo algoritmo de Luhn'}
                  slotProps={{ htmlInput: { inputMode: 'numeric', maxLength: 20 } }}
                  {...register('imei', {
                    validate: (valor) => {
                      if (!valor || !valor.trim()) return true;
                      return validarImeiLuhn(valor) || 'IMEI inválido: informe 15 dígitos válidos (Luhn).';
                    },
                    onChange: () => {
                      if (resultadoImei) setResultadoImei(null);
                    },
                  })}
                />
                <Button
                  variant="outlined"
                  size="medium"
                  disabled={validandoImei}
                  startIcon={validandoImei ? <CircularProgress size={16} /> : <ShieldOutlined fontSize="small" />}
                  onClick={verificarSituacaoImei}
                  sx={{ mt: { sm: 0.5 }, flexShrink: 0, whiteSpace: 'nowrap' }}
                >
                  Verificar IMEI
                </Button>
              </Stack>

              {resultadoImei && (
                <Alert
                  severity={
                    resultadoImei.bloqueado
                      ? 'error'
                      : resultadoImei.situacao === 'REGULAR'
                        ? 'success'
                        : 'info'
                  }
                  action={
                    resultadoImei.urlVerificacaoManual ? (
                      <Button
                        component="a"
                        href={resultadoImei.urlVerificacaoManual}
                        target="_blank"
                        rel="noopener noreferrer"
                        color="inherit"
                        size="small"
                        endIcon={<OpenInNewOutlined fontSize="inherit" />}
                      >
                        Anatel
                      </Button>
                    ) : null
                  }
                >
                  {resultadoImei.mensagem}
                </Alert>
              )}

              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                <TextField
                  label="Número de Série"
                  fullWidth
                  error={Boolean(errors.numeroSerie)}
                  helperText={errors.numeroSerie?.message}
                  {...register('numeroSerie')}
                />
                <TextField
                  label="Cor"
                  fullWidth
                  error={Boolean(errors.cor)}
                  helperText={errors.cor?.message}
                  {...register('cor')}
                />
              </Stack>

              <TextField
                label="Observações"
                fullWidth
                multiline
                minRows={2}
                error={Boolean(errors.observacoes)}
                helperText={errors.observacoes?.message}
                {...register('observacoes')}
              />
            </Stack>
          </form>
        ) : (
          <Stack spacing={2}>
            {erroLista && <Alert severity="error">{erroLista}</Alert>}
            <TableContainer component={Paper} variant="outlined">
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Marca / Modelo</TableCell>
                    <TableCell>IMEI</TableCell>
                    <TableCell>Cor</TableCell>
                    <TableCell>Origem</TableCell>
                    <TableCell align="right">Ações</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {carregandoLista ? (
                    [0, 1].map((linha) => (
                      <TableRow key={linha}>
                        <TableCell><Skeleton variant="text" width="70%" /></TableCell>
                        <TableCell><Skeleton variant="text" width="80%" /></TableCell>
                        <TableCell><Skeleton variant="text" width="50%" /></TableCell>
                        <TableCell><Skeleton variant="rounded" width={72} height={22} /></TableCell>
                        <TableCell align="right"><Skeleton variant="circular" width={26} height={26} sx={{ ml: 'auto' }} /></TableCell>
                      </TableRow>
                    ))
                  ) : aparelhos.length === 0 ? (
                    <TableRow>
                      <TableCell colSpan={5} align="center" sx={{ py: 4 }}>
                        <Typography variant="body2" color="text.secondary">
                          Nenhum aparelho vinculado a este cliente.
                        </Typography>
                      </TableCell>
                    </TableRow>
                  ) : (
                    aparelhos.map((aparelho) => (
                      <TableRow key={aparelho.id} hover>
                        <TableCell>
                          <Typography variant="body2" fontWeight={500}>
                            {aparelho.marca} {aparelho.modelo}
                          </Typography>
                          {aparelho.numeroSerie && (
                            <Typography variant="caption" color="text.secondary">
                              S/N: {aparelho.numeroSerie}
                            </Typography>
                          )}
                        </TableCell>
                        <TableCell className="dado-tecnico">{aparelho.imei || '—'}</TableCell>
                        <TableCell>{aparelho.cor || '—'}</TableCell>
                        <TableCell>
                          <Chip
                            label={aparelho.celularId ? 'Catálogo' : 'Manual'}
                            size="small"
                            color={aparelho.celularId ? 'primary' : 'default'}
                            variant="outlined"
                          />
                        </TableCell>
                        <TableCell align="right">
                          <IconButton
                            aria-label={`Editar aparelho ${aparelho.marca} ${aparelho.modelo}`}
                            size="small"
                            onClick={() => abrirEdicaoAparelho(aparelho)}
                          >
                            <EditOutlined fontSize="small" />
                          </IconButton>
                        </TableCell>
                      </TableRow>
                    ))
                  )}
                </TableBody>
              </Table>
            </TableContainer>
          </Stack>
        )}
      </DialogContent>

      <DialogActions sx={{ px: 3, py: 2 }}>
        {exibindoForm ? (
          <>
            <Button onClick={() => setExibindoForm(false)} color="inherit">
              Voltar para Lista
            </Button>
            <Button type="submit" form="form-aparelho" variant="contained" disabled={isSubmitting}>
              {isSubmitting ? <CircularProgress size={20} color="inherit" /> : 'Salvar Aparelho'}
            </Button>
          </>
        ) : (
          <Button onClick={aoFechar} color="inherit">
            Fechar
          </Button>
        )}
      </DialogActions>
    </Dialog>
  );
}
