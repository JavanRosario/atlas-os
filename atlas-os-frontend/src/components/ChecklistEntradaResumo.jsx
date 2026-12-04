import { Box, Chip, Paper, Stack, Typography } from '@mui/material';
import BatteryChargingFullOutlined from '@mui/icons-material/BatteryChargingFullOutlined';
import NotesOutlined from '@mui/icons-material/NotesOutlined';
import PowerSettingsNewOutlined from '@mui/icons-material/PowerSettingsNewOutlined';
import SimCardOutlined from '@mui/icons-material/SimCardOutlined';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import { ITENS_FUNCIONAIS_CHECKLIST } from './ChecklistEntradaEditor';
import { TOKENS } from '../theme/temaCorporativo';

const ITENS_RESUMO = [
  {
    chave: 'liga',
    rotulo: 'Liga',
    Icone: PowerSettingsNewOutlined,
    corAtivo: 'success',
    corInativo: 'error',
  },
  {
    chave: 'telaQuebrada',
    rotulo: 'Tela quebrada',
    Icone: SmartphoneOutlined,
    corAtivo: 'warning',
    corInativo: 'default',
  },
  {
    chave: 'chipIncluso',
    rotulo: 'Chip / bandeja',
    Icone: SimCardOutlined,
    corAtivo: 'primary',
    corInativo: 'default',
  },
  {
    chave: 'carregadorIncluso',
    rotulo: 'Carregador',
    Icone: BatteryChargingFullOutlined,
    corAtivo: 'primary',
    corInativo: 'default',
  },
];

const STATUS_FUNCIONAL_META = {
  OK: { rotulo: 'OK', cor: 'success', variant: 'filled' },
  DEFEITO: { rotulo: 'Defeito', cor: 'error', variant: 'filled' },
  NAO_TESTADO: { rotulo: 'Não testado', cor: 'default', variant: 'outlined' },
};

/**
 * Exibição resumida e semântica do checklist físico e funcional de entrada na tela de detalhe da OS.
 */
export function ChecklistEntradaResumo({ checklist }) {
  if (!checklist) {
    return null;
  }

  const observacoes = checklist.observacoesChecklist?.trim();
  const itensFuncionaisPreenchidos = ITENS_FUNCIONAIS_CHECKLIST.filter((item) => Boolean(checklist[item.chave]));

  return (
    <Box>
      <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 1 }}>
        Checklist de entrada
      </Typography>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 1 }}>
        {ITENS_RESUMO.map((item) => {
          const ativo = Boolean(checklist[item.chave]);
          const Icone = item.Icone;
          const corChip = ativo ? item.corAtivo : item.corInativo;

          return (
            <Paper
              key={item.chave}
              variant="outlined"
              sx={{
                px: 1.5,
                py: 1,
                bgcolor: TOKENS.bgCanvas,
                borderColor: TOKENS.borderSubtle,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 1.5,
              }}
            >
              <Stack direction="row" spacing={1} alignItems="center" sx={{ minWidth: 0 }}>
                <Icone fontSize="small" sx={{ color: TOKENS.fgSecondary, flexShrink: 0 }} />
                <Typography variant="body2" fontWeight={500} noWrap>
                  {item.rotulo}
                </Typography>
              </Stack>

              <Chip
                label={ativo ? 'Sim' : 'Não'}
                size="small"
                color={corChip}
                variant={ativo ? 'filled' : 'outlined'}
                sx={{ fontWeight: 600, minWidth: 52 }}
              />
            </Paper>
          );
        })}
      </Box>

      {itensFuncionaisPreenchidos.length > 0 && (
        <Box sx={{ mt: 1.5 }}>
          <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.75 }}>
            Testes funcionais na entrada
          </Typography>
          <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 1 }}>
            {itensFuncionaisPreenchidos.map((item) => {
              const Icone = item.Icone;
              const meta = STATUS_FUNCIONAL_META[checklist[item.chave]] || {
                rotulo: checklist[item.chave],
                cor: 'default',
                variant: 'outlined',
              };
              return (
                <Paper
                  key={item.chave}
                  variant="outlined"
                  sx={{
                    px: 1.5,
                    py: 0.85,
                    bgcolor: TOKENS.bgCanvas,
                    borderColor: TOKENS.borderSubtle,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    gap: 1.5,
                  }}
                >
                  <Stack direction="row" spacing={1} alignItems="center" sx={{ minWidth: 0 }}>
                    <Icone fontSize="small" sx={{ color: TOKENS.fgSecondary, flexShrink: 0 }} />
                    <Typography variant="body2" fontWeight={500} noWrap>
                      {item.titulo}
                    </Typography>
                  </Stack>
                  <Chip
                    label={meta.rotulo}
                    size="small"
                    color={meta.cor}
                    variant={meta.variant}
                    sx={{ fontWeight: 600 }}
                  />
                </Paper>
              );
            })}
          </Box>
        </Box>
      )}

      {observacoes && (
        <Paper
          variant="outlined"
          sx={{
            mt: 1.25,
            px: 1.5,
            py: 1.25,
            bgcolor: TOKENS.bgCanvas,
            borderColor: TOKENS.borderSubtle,
          }}
        >
          <Stack direction="row" spacing={1} alignItems="flex-start">
            <NotesOutlined fontSize="small" sx={{ color: TOKENS.accent, mt: 0.2, flexShrink: 0 }} />
            <Box>
              <Typography variant="caption" color="text.secondary" fontWeight={600} display="block">
                Observações físicas da entrada
              </Typography>
              <Typography variant="body2" color="text.primary">
                {observacoes}
              </Typography>
            </Box>
          </Stack>
        </Paper>
      )}
    </Box>
  );
}
