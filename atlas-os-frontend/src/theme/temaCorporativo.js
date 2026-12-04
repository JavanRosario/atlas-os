import { createTheme } from '@mui/material/styles';
import { ptBR } from '@mui/material/locale';

export const temaCorporativo = createTheme(
  {
    palette: {
      mode: 'light',
      primary: {
        main: '#1E3A8A',
        light: '#3B5998',
        dark: '#172554',
      },
      secondary: {
        main: '#475569',
      },
      background: {
        default: '#F8FAFC',
        paper: '#FFFFFF',
      },
      divider: '#E2E8F0',
      text: {
        primary: '#0F172A',
        secondary: '#475569',
      },
    },
    typography: {
      fontFamily: "'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif",
      h5: {
        fontWeight: 600,
        letterSpacing: '-0.02em',
      },
      button: {
        textTransform: 'none',
        fontWeight: 600,
      },
    },
    shape: {
      borderRadius: 10,
    },
    components: {
      MuiCard: {
        styleOverrides: {
          root: {
            border: '1px solid #E2E8F0',
            boxShadow: '0 4px 20px rgba(15, 23, 42, 0.05)',
          },
        },
      },
      MuiButton: {
        defaultProps: {
          disableElevation: true,
        },
      },
    },
  },
  ptBR
);
