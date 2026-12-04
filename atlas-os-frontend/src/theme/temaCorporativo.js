import { createTheme } from '@mui/material/styles';
import { ptBR } from '@mui/material/locale';

export const TOKENS = {
  bgCanvas: '#FAFAFA',
  bgSurface: '#FFFFFF',
  bgSubtle: '#F4F4F5',
  bgHover: '#EBEBEE',
  fgPrimary: '#18181B',
  fgSecondary: '#52525B',
  fgMuted: '#71717A',
  borderSubtle: '#E4E4E7',
  borderStrong: '#D4D4D8',
  accent: '#1E3A8A',
  accentHover: '#172554',
  accentSoft: '#EFF6FF',
  accentBorder: '#BFDBFE',
  success: '#15803D',
  danger: '#B91C1C',
  warning: '#B45309',
  fontSans: "'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif",
  fontMono: "'JetBrains Mono', ui-monospace, SFMono-Regular, Menlo, Consolas, monospace",
};

export const temaCorporativo = createTheme(
  {
    palette: {
      mode: 'light',
      primary: {
        main: TOKENS.accent,
        dark: TOKENS.accentHover,
        light: '#3B82F6',
        contrastText: '#FFFFFF',
      },
      secondary: {
        main: TOKENS.fgSecondary,
      },
      success: {
        main: TOKENS.success,
      },
      error: {
        main: TOKENS.danger,
      },
      warning: {
        main: TOKENS.warning,
      },
      background: {
        default: TOKENS.bgCanvas,
        paper: TOKENS.bgSurface,
      },
      divider: TOKENS.borderSubtle,
      text: {
        primary: TOKENS.fgPrimary,
        secondary: TOKENS.fgSecondary,
      },
    },
    typography: {
      fontFamily: TOKENS.fontSans,
      h4: {
        fontWeight: 600,
        letterSpacing: '-0.03em',
        lineHeight: 1.15,
      },
      h5: {
        fontWeight: 600,
        letterSpacing: '-0.025em',
        lineHeight: 1.2,
      },
      h6: {
        fontWeight: 600,
        letterSpacing: '-0.02em',
        lineHeight: 1.25,
      },
      subtitle1: {
        fontWeight: 600,
        letterSpacing: '-0.01em',
      },
      body1: {
        lineHeight: 1.6,
      },
      body2: {
        lineHeight: 1.55,
      },
      button: {
        textTransform: 'none',
        fontWeight: 600,
        letterSpacing: '-0.01em',
      },
    },
    shape: {
      borderRadius: 8,
    },
    components: {
      MuiCssBaseline: {
        styleOverrides: {
          body: {
            backgroundColor: TOKENS.bgCanvas,
            color: TOKENS.fgPrimary,
          },
        },
      },
      MuiPaper: {
        defaultProps: {
          elevation: 0,
        },
        styleOverrides: {
          outlined: {
            borderColor: TOKENS.borderSubtle,
            borderRadius: 10,
            backgroundImage: 'none',
          },
        },
      },
      MuiCard: {
        styleOverrides: {
          root: {
            border: `1px solid ${TOKENS.borderSubtle}`,
            borderRadius: 10,
            boxShadow: '0 1px 2px rgba(24, 24, 27, 0.04)',
          },
        },
      },
      MuiButton: {
        defaultProps: {
          disableElevation: true,
        },
        styleOverrides: {
          root: {
            borderRadius: 8,
            paddingInline: 16,
            transition: 'background-color 150ms cubic-bezier(0.22, 1, 0.36, 1), border-color 150ms cubic-bezier(0.22, 1, 0.36, 1)',
          },
          containedPrimary: {
            '&:hover': {
              backgroundColor: TOKENS.accentHover,
            },
          },
          outlined: {
            borderColor: TOKENS.borderStrong,
            '&:hover': {
              borderColor: TOKENS.fgSecondary,
              backgroundColor: TOKENS.bgSubtle,
            },
          },
        },
      },
      MuiOutlinedInput: {
        styleOverrides: {
          root: {
            borderRadius: 8,
            backgroundColor: TOKENS.bgSurface,
            '& .MuiOutlinedInput-notchedOutline': {
              borderColor: TOKENS.borderSubtle,
            },
            '&:hover .MuiOutlinedInput-notchedOutline': {
              borderColor: TOKENS.borderStrong,
            },
            '&.Mui-focused .MuiOutlinedInput-notchedOutline': {
              borderWidth: 1.5,
              borderColor: TOKENS.accent,
            },
          },
        },
      },
      MuiTableHead: {
        styleOverrides: {
          root: {
            '& .MuiTableCell-head': {
              backgroundColor: TOKENS.bgSubtle,
              color: TOKENS.fgSecondary,
              fontSize: '0.72rem',
              fontWeight: 600,
              textTransform: 'uppercase',
              letterSpacing: '0.05em',
              borderBottom: `1px solid ${TOKENS.borderSubtle}`,
              paddingTop: 10,
              paddingBottom: 10,
            },
          },
        },
      },
      MuiTableCell: {
        styleOverrides: {
          root: {
            borderBottomColor: TOKENS.borderSubtle,
            paddingTop: 12,
            paddingBottom: 12,
          },
        },
      },
      MuiTableRow: {
        styleOverrides: {
          hover: {
            '&:hover': {
              backgroundColor: '#F9FAFB !important',
            },
          },
        },
      },
      MuiChip: {
        styleOverrides: {
          root: {
            borderRadius: 6,
            fontWeight: 500,
            fontSize: '0.75rem',
          },
        },
      },
      MuiDialog: {
        styleOverrides: {
          paper: {
            borderRadius: 12,
            border: `1px solid ${TOKENS.borderSubtle}`,
            boxShadow: '0 8px 30px rgba(24, 24, 27, 0.12)',
          },
        },
      },
      MuiAlert: {
        styleOverrides: {
          root: {
            borderRadius: 8,
            border: '1px solid transparent',
          },
          standardError: {
            backgroundColor: '#FEF2F2',
            borderColor: '#FECACA',
            color: '#991B1B',
          },
          standardInfo: {
            backgroundColor: TOKENS.accentSoft,
            borderColor: TOKENS.accentBorder,
            color: '#1E3A8A',
          },
        },
      },
    },
  },
  ptBR
);
