import { useCallback, useEffect, useState } from 'react';
import {
  Alert,
  Box,
  Chip,
  InputAdornment,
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
  Typography,
} from '@mui/material';
import SearchOutlined from '@mui/icons-material/SearchOutlined';
import { extrairProblemaApi } from '../api/apiClient';
import { celularService } from '../services/celularService';

export function CelularesPage() {
  const [celulares, setCelulares] = useState([]);
  const [totalElementos, setTotalElementos] = useState(0);
  const [pagina, setPagina] = useState(0);
  const [tamanhoPagina, setTamanhoPagina] = useState(10);
  const [fabricante, setFabricante] = useState('');
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState('');

  const carregar = useCallback(async (fabAtual, pageAtual, sizeAtual) => {
    setCarregando(true);
    setErroLista('');
    try {
      const resp = await celularService.listarPaginado({
        fabricante: fabAtual,
        page: pageAtual,
        size: sizeAtual,
      });
      setCelulares(resp.content);
      setTotalElementos(resp.totalElements);
    } catch (error) {
      setErroLista(extrairProblemaApi(error).mensagem);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregar(fabricante, pagina, tamanhoPagina);
  }, [fabricante, pagina, tamanhoPagina, carregar]);

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h5" component="h1">
          Catálogo Global de Celulares
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Base técnica de especificações utilizada no vínculo de aparelhos e atendimento de bancada
        </Typography>
      </Box>

      <TextField
        placeholder="Filtrar por fabricante (ex.: Apple, Samsung, Xiaomi)..."
        size="small"
        value={fabricante}
        onChange={(e) => {
          setFabricante(e.target.value);
          setPagina(0);
        }}
        sx={{ maxWidth: 420, bgcolor: 'background.paper' }}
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

      {erroLista && <Alert severity="error">{erroLista}</Alert>}

      <Paper variant="outlined">
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Fabricante</TableCell>
                <TableCell>Modelo</TableCell>
                <TableCell>Memória / Armaz.</TableCell>
                <TableCell>Conector</TableCell>
                <TableCell>Processador</TableCell>
                <TableCell>5G</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {carregando ? (
                [0, 1, 2, 3].map((linha) => (
                  <TableRow key={linha}>
                    <TableCell><Skeleton variant="text" width="60%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="75%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="55%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="65%" /></TableCell>
                    <TableCell><Skeleton variant="text" width="70%" /></TableCell>
                    <TableCell><Skeleton variant="rounded" width={46} height={22} /></TableCell>
                  </TableRow>
                ))
              ) : celulares.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} align="center" sx={{ py: 4 }}>
                    <Typography variant="body2" color="text.secondary">
                      Nenhum celular encontrado para o filtro informado.
                    </Typography>
                  </TableCell>
                </TableRow>
              ) : (
                celulares.map((c) => (
                  <TableRow key={c.id} hover>
                    <TableCell sx={{ fontWeight: 600 }}>{c.fabricante}</TableCell>
                    <TableCell>{c.modelo}</TableCell>
                    <TableCell className="dado-tecnico">
                      {c.memoriaRam ? `${c.memoriaRam}GB` : '—'} / {c.armazenamento ? `${c.armazenamento}GB` : '—'}
                    </TableCell>
                    <TableCell className="dado-tecnico">{c.conectorDeCarga || '—'}</TableCell>
                    <TableCell>{c.processador || '—'}</TableCell>
                    <TableCell>
                      <Chip
                        label={c.tem5g ? '5G' : '4G'}
                        size="small"
                        color={c.tem5g ? 'primary' : 'default'}
                        variant="outlined"
                        sx={{ fontFamily: 'var(--font-mono)', fontSize: '0.7rem' }}
                      />
                    </TableCell>
                  </TableRow>
                ))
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
    </Stack>
  );
}
