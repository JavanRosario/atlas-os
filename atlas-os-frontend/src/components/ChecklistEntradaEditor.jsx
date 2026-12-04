import {
  Box,
  Divider,
  Paper,
  Stack,
  TextField,
  ToggleButton,
  ToggleButtonGroup,
  Typography,
} from '@mui/material';
import BatteryChargingFullOutlined from '@mui/icons-material/BatteryChargingFullOutlined';
import CameraFrontOutlined from '@mui/icons-material/CameraFrontOutlined';
import CameraRearOutlined from '@mui/icons-material/CameraRearOutlined';
import FingerprintOutlined from '@mui/icons-material/FingerprintOutlined';
import FlashlightOnOutlined from '@mui/icons-material/FlashlightOnOutlined';
import MicOutlined from '@mui/icons-material/MicOutlined';
import NotesOutlined from '@mui/icons-material/NotesOutlined';
import PowerSettingsNewOutlined from '@mui/icons-material/PowerSettingsNewOutlined';
import RadioButtonCheckedOutlined from '@mui/icons-material/RadioButtonCheckedOutlined';
import SimCardOutlined from '@mui/icons-material/SimCardOutlined';
import SmartphoneOutlined from '@mui/icons-material/SmartphoneOutlined';
import UsbOutlined from '@mui/icons-material/UsbOutlined';
import VolumeUpOutlined from '@mui/icons-material/VolumeUpOutlined';
import WifiOutlined from '@mui/icons-material/WifiOutlined';
import { TOKENS } from '../theme/temaCorporativo';

const ITENS_INSPECAO = [
  {
    chave: 'liga',
    titulo: 'Aparelho liga?',
    descricao: 'Liga normalmente ao pressionar power',
    Icone: PowerSettingsNewOutlined,
    grupoAriaLabel: 'Estado de funcionamento',
    ariaSim: 'Aparelho liga: Sim',
    ariaNao: 'Aparelho liga: Não',
    tipoSemantica: 'positivoSim',
  },
  {
    chave: 'telaQuebrada',
    titulo: 'Tela trincada?',
    descricao: 'Vidro ou display com trinca/quebra',
    Icone: SmartphoneOutlined,
    grupoAriaLabel: 'Condição da tela',
    ariaSim: 'Tela quebrada: Sim',
    ariaNao: 'Tela trincada: Não',
    tipoSemantica: 'alertaSim',
  },
  {
    chave: 'chipIncluso',
    titulo: 'Veio com chip / bandeja?',
    descricao: 'SIM card ou cartão SD entregue',
    Icone: SimCardOutlined,
    grupoAriaLabel: 'Chip ou bandeja',
    ariaSim: 'Chip incluso: Sim',
    ariaNao: 'Chip incluso: Não',
    tipoSemantica: 'neutroPositivo',
  },
  {
    chave: 'carregadorIncluso',
    titulo: 'Veio com carregador?',
    descricao: 'Cabo ou fonte deixado no balcão',
    Icone: BatteryChargingFullOutlined,
    grupoAriaLabel: 'Carregador ou cabo',
    ariaSim: 'Carregador incluso: Sim',
    ariaNao: 'Carregador incluso: Não',
    tipoSemantica: 'neutroPositivo',
  },
];

export const ITENS_FUNCIONAIS_CHECKLIST = [
  { chave: 'somAltoFalante', titulo: 'Som / Alto-falante', Icone: VolumeUpOutlined },
  { chave: 'microfone', titulo: 'Microfone', Icone: MicOutlined },
  { chave: 'conectorCarga', titulo: 'Conector de carga', Icone: UsbOutlined },
  { chave: 'lanternaFlash', titulo: 'Lanterna / Flash', Icone: FlashlightOnOutlined },
  { chave: 'cameraFrontal', titulo: 'Câmera frontal', Icone: CameraFrontOutlined },
  { chave: 'cameraTraseira', titulo: 'Câmera traseira', Icone: CameraRearOutlined },
  { chave: 'biometriaFaceId', titulo: 'Biometria / Face ID', Icone: FingerprintOutlined },
  { chave: 'wifiSinal', titulo: 'Wi-Fi / Sinal', Icone: WifiOutlined },
  { chave: 'botoesFisicos', titulo: 'Botões físicos', Icone: RadioButtonCheckedOutlined },
];

function obterEstiloEstado(tipoSemantica, ativo) {
  if (tipoSemantica === 'positivoSim') {
    return ativo
      ? {
          borda: '#BBF7D0',
          fundo: '#F0FDF4',
          iconeCor: TOKENS.success,
          iconeFundo: '#DCFCE7',
          simSelectedBg: '#DCFCE7',
          simSelectedColor: TOKENS.success,
          simSelectedBorder: '#86EFAC',
          naoSelectedBg: TOKENS.bgSubtle,
          naoSelectedColor: TOKENS.fgPrimary,
          naoSelectedBorder: TOKENS.borderStrong,
        }
      : {
          borda: '#FECACA',
          fundo: '#FEF2F2',
          iconeCor: TOKENS.danger,
          iconeFundo: '#FEE2E2',
          simSelectedBg: '#DCFCE7',
          simSelectedColor: TOKENS.success,
          simSelectedBorder: '#86EFAC',
          naoSelectedBg: '#FEE2E2',
          naoSelectedColor: TOKENS.danger,
          naoSelectedBorder: '#FCA5A5',
        };
  }

  if (tipoSemantica === 'alertaSim') {
    return ativo
      ? {
          borda: '#FDE68A',
          fundo: '#FFFBEB',
          iconeCor: TOKENS.warning,
          iconeFundo: '#FEF3C7',
          simSelectedBg: '#FEF3C7',
          simSelectedColor: TOKENS.warning,
          simSelectedBorder: '#FCD34D',
          naoSelectedBg: '#DCFCE7',
          naoSelectedColor: TOKENS.success,
          naoSelectedBorder: '#86EFAC',
        }
      : {
          borda: TOKENS.borderSubtle,
          fundo: TOKENS.bgSurface,
          iconeCor: TOKENS.fgSecondary,
          iconeFundo: TOKENS.bgSubtle,
          simSelectedBg: '#FEF3C7',
          simSelectedColor: TOKENS.warning,
          simSelectedBorder: '#FCD34D',
          naoSelectedBg: TOKENS.bgSubtle,
          naoSelectedColor: TOKENS.fgPrimary,
          naoSelectedBorder: TOKENS.borderStrong,
        };
  }

  return ativo
    ? {
        borda: TOKENS.accentBorder,
        fundo: TOKENS.accentSoft,
        iconeCor: TOKENS.accent,
        iconeFundo: '#DBEAFE',
        simSelectedBg: '#DBEAFE',
        simSelectedColor: TOKENS.accent,
        simSelectedBorder: TOKENS.accentBorder,
        naoSelectedBg: TOKENS.bgSubtle,
        naoSelectedColor: TOKENS.fgPrimary,
        naoSelectedBorder: TOKENS.borderStrong,
      }
    : {
        borda: TOKENS.borderSubtle,
        fundo: TOKENS.bgSurface,
        iconeCor: TOKENS.fgSecondary,
        iconeFundo: TOKENS.bgSubtle,
        simSelectedBg: '#DBEAFE',
        simSelectedColor: TOKENS.accent,
        simSelectedBorder: TOKENS.accentBorder,
        naoSelectedBg: TOKENS.bgSubtle,
        naoSelectedColor: TOKENS.fgPrimary,
        naoSelectedBorder: TOKENS.borderStrong,
      };
}

/**
 * Editor interativo de inspeção física e funcional na entrada do aparelho no balcão.
 */
export function ChecklistEntradaEditor({
  valor,
  aoAlterar,
  observacoes = '',
  aoAlterarObservacoes,
  observacoesProps,
  erroObservacoes,
}) {
  const checklistBase = {
    ...(valor || {}),
    liga: Boolean(valor?.liga),
    telaQuebrada: Boolean(valor?.telaQuebrada),
    chipIncluso: Boolean(valor?.chipIncluso),
    carregadorIncluso: Boolean(valor?.carregadorIncluso),
  };

  const atualizarCampo = (chave, novoEstado) => {
    aoAlterar({
      ...checklistBase,
      [chave]: novoEstado,
    });
  };

  return (
    <Paper variant="outlined" sx={{ p: 2.5, bgcolor: TOKENS.bgCanvas, borderColor: TOKENS.borderSubtle }}>
      <Stack spacing={2.25}>
        <Box>
          <Typography
            sx={{
              fontSize: '0.72rem',
              fontWeight: 600,
              letterSpacing: '0.05em',
              textTransform: 'uppercase',
              color: TOKENS.fgMuted,
            }}
          >
            Checklist físico de entrada
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Confira as condições visuais e acessórios recebidos no balcão antes de emitir a OS.
          </Typography>
        </Box>

        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 1.5 }}>
          {ITENS_INSPECAO.map((item) => {
            const ativo = checklistBase[item.chave];
            const estilo = obterEstiloEstado(item.tipoSemantica, ativo);
            const Icone = item.Icone;

            return (
              <Paper
                key={item.chave}
                variant="outlined"
                sx={{
                  p: 1.75,
                  bgcolor: estilo.fundo,
                  borderColor: estilo.borda,
                  display: 'flex',
                  flexDirection: 'column',
                  justifyContent: 'space-between',
                  gap: 1.5,
                  transition: 'background-color 150ms ease, border-color 150ms ease',
                }}
              >
                <Stack direction="row" spacing={1.5} alignItems="flex-start">
                  <Box
                    sx={{
                      width: 36,
                      height: 36,
                      borderRadius: 1.5,
                      bgcolor: estilo.iconeFundo,
                      color: estilo.iconeCor,
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      flexShrink: 0,
                    }}
                  >
                    <Icone fontSize="small" />
                  </Box>
                  <Box sx={{ minWidth: 0 }}>
                    <Typography variant="body2" fontWeight={600} color="text.primary">
                      {item.titulo}
                    </Typography>
                    <Typography variant="caption" color="text.secondary" sx={{ display: 'block', lineHeight: 1.35 }}>
                      {item.descricao}
                    </Typography>
                  </Box>
                </Stack>

                <ToggleButtonGroup
                  exclusive
                  fullWidth
                  size="small"
                  value={ativo}
                  aria-label={item.grupoAriaLabel}
                  onChange={(_, novoValor) => {
                    if (novoValor !== null) {
                      atualizarCampo(item.chave, novoValor);
                    }
                  }}
                  sx={{
                    bgcolor: TOKENS.bgSurface,
                    '& .MuiToggleButton-root': {
                      py: 0.6,
                      fontSize: '0.8rem',
                      fontWeight: 600,
                      borderColor: TOKENS.borderSubtle,
                      color: TOKENS.fgSecondary,
                    },
                  }}
                >
                  <ToggleButton
                    value={true}
                    aria-label={item.ariaSim}
                    sx={{
                      '&.Mui-selected': {
                        bgcolor: estilo.simSelectedBg,
                        color: estilo.simSelectedColor,
                        borderColor: estilo.simSelectedBorder,
                        '&:hover': { bgcolor: estilo.simSelectedBg },
                      },
                    }}
                  >
                    Sim
                  </ToggleButton>
                  <ToggleButton
                    value={false}
                    aria-label={item.ariaNao}
                    sx={{
                      '&.Mui-selected': {
                        bgcolor: estilo.naoSelectedBg,
                        color: estilo.naoSelectedColor,
                        borderColor: estilo.naoSelectedBorder,
                        '&:hover': { bgcolor: estilo.naoSelectedBg },
                      },
                    }}
                  >
                    Não
                  </ToggleButton>
                </ToggleButtonGroup>
              </Paper>
            );
          })}
        </Box>

        <Divider />

        <Box>
          <Typography
            sx={{
              fontSize: '0.72rem',
              fontWeight: 600,
              letterSpacing: '0.05em',
              textTransform: 'uppercase',
              color: TOKENS.fgMuted,
            }}
          >
            Testes funcionais na bancada (opcional)
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Marque OK, Defeito ou Não testado para som, microfone, conector, lanterna, câmeras e demais funções.
          </Typography>
        </Box>

        <Box
          sx={{
            display: 'grid',
            gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, minmax(0, 1fr))', md: 'repeat(3, minmax(0, 1fr))' },
            gap: 1.25,
          }}
        >
          {ITENS_FUNCIONAIS_CHECKLIST.map((item) => {
            const statusAtual = checklistBase[item.chave] || null;
            const Icone = item.Icone;
            const bordaCard =
              statusAtual === 'OK'
                ? '#BBF7D0'
                : statusAtual === 'DEFEITO'
                  ? '#FECACA'
                  : TOKENS.borderSubtle;

            return (
              <Paper
                key={item.chave}
                variant="outlined"
                sx={{
                  p: 1.25,
                  bgcolor: TOKENS.bgSurface,
                  borderColor: bordaCard,
                  display: 'flex',
                  flexDirection: 'column',
                  gap: 1,
                }}
              >
                <Stack direction="row" spacing={1} alignItems="center">
                  <Icone fontSize="small" sx={{ color: TOKENS.fgSecondary, flexShrink: 0 }} />
                  <Typography variant="body2" fontWeight={600} noWrap>
                    {item.titulo}
                  </Typography>
                </Stack>

                <ToggleButtonGroup
                  exclusive
                  fullWidth
                  size="small"
                  value={statusAtual}
                  aria-label={item.titulo}
                  onChange={(_, novoStatus) => atualizarCampo(item.chave, novoStatus)}
                  sx={{
                    '& .MuiToggleButton-root': {
                      py: 0.4,
                      px: 0.5,
                      fontSize: '0.7rem',
                      fontWeight: 600,
                      textTransform: 'none',
                    },
                  }}
                >
                  <ToggleButton
                    value="OK"
                    aria-label={`${item.titulo}: OK`}
                    sx={{
                      '&.Mui-selected': {
                        bgcolor: '#DCFCE7',
                        color: TOKENS.success,
                        borderColor: '#86EFAC',
                        '&:hover': { bgcolor: '#DCFCE7' },
                      },
                    }}
                  >
                    OK
                  </ToggleButton>
                  <ToggleButton
                    value="DEFEITO"
                    aria-label={`${item.titulo}: Defeito`}
                    sx={{
                      '&.Mui-selected': {
                        bgcolor: '#FEE2E2',
                        color: TOKENS.danger,
                        borderColor: '#FCA5A5',
                        '&:hover': { bgcolor: '#FEE2E2' },
                      },
                    }}
                  >
                    Defeito
                  </ToggleButton>
                  <ToggleButton
                    value="NAO_TESTADO"
                    aria-label={`${item.titulo}: Não testado`}
                    sx={{
                      '&.Mui-selected': {
                        bgcolor: TOKENS.bgSubtle,
                        color: TOKENS.fgPrimary,
                        borderColor: TOKENS.borderStrong,
                      },
                    }}
                  >
                    N/T
                  </ToggleButton>
                </ToggleButtonGroup>
              </Paper>
            );
          })}
        </Box>

        <Paper
          variant="outlined"
          sx={{
            p: 2,
            bgcolor: TOKENS.bgSurface,
            borderColor: TOKENS.borderSubtle,
          }}
        >
          <Stack direction="row" spacing={1} alignItems="center" sx={{ mb: 1.25 }}>
            <NotesOutlined fontSize="small" sx={{ color: TOKENS.accent }} />
            <Typography variant="body2" fontWeight={600} color="text.primary">
              Observações físicas da entrada
            </Typography>
          </Stack>
          <TextField
            label="Observações físicas da entrada (opcional)"
            placeholder="Ex.: marcas de uso na lateral, tampa traseira solta, película arranhada..."
            fullWidth
            multiline
            minRows={2}
            size="small"
            slotProps={{ htmlInput: { maxLength: 500 } }}
            error={Boolean(erroObservacoes)}
            helperText={erroObservacoes || 'Registre avarias visíveis, riscos ou detalhes para resguardo do balcão.'}
            {...(observacoesProps || {
              value: observacoes,
              onChange: (e) => aoAlterarObservacoes?.(e.target.value),
            })}
          />
        </Paper>
      </Stack>
    </Paper>
  );
}
