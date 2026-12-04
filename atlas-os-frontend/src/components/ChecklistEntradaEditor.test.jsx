import { useState } from 'react';
import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ThemeProvider } from '@mui/material';
import { ChecklistEntradaEditor } from './ChecklistEntradaEditor';
import { temaCorporativo } from '../theme/temaCorporativo';

function WrapperChecklist({ onChecklistChange, onObservacoesChange }) {
  const [valor, setValor] = useState({
    liga: true,
    telaQuebrada: false,
    chipIncluso: false,
    carregadorIncluso: false,
  });
  const [observacoes, setObservacoes] = useState('');

  return (
    <ThemeProvider theme={temaCorporativo}>
      <ChecklistEntradaEditor
        valor={valor}
        aoAlterar={(novo) => {
          setValor(novo);
          onChecklistChange?.(novo);
        }}
        observacoes={observacoes}
        aoAlterarObservacoes={(texto) => {
          setObservacoes(texto);
          onObservacoesChange?.(texto);
        }}
      />
    </ThemeProvider>
  );
}

describe('ChecklistEntradaEditor', () => {
  it('deve alternar Sim/Não nos 4 itens de inspeção e preencher observações físicas', async () => {
    const user = userEvent.setup();
    const onChecklistChange = vi.fn();
    const onObservacoesChange = vi.fn();

    render(
      <WrapperChecklist
        onChecklistChange={onChecklistChange}
        onObservacoesChange={onObservacoesChange}
      />
    );

    const btnLigaSim = screen.getByRole('button', { name: 'Aparelho liga: Sim' });
    const btnLigaNao = screen.getByRole('button', { name: 'Aparelho liga: Não' });
    const btnTelaSim = screen.getByRole('button', { name: 'Tela quebrada: Sim' });
    const btnTelaNao = screen.getByRole('button', { name: 'Tela trincada: Não' });
    const btnChipSim = screen.getByRole('button', { name: 'Chip incluso: Sim' });
    const btnCarregadorSim = screen.getByRole('button', { name: 'Carregador incluso: Sim' });

    expect(btnLigaSim).toHaveAttribute('aria-pressed', 'true');
    expect(btnTelaNao).toHaveAttribute('aria-pressed', 'true');

    await user.click(btnLigaNao);
    expect(btnLigaNao).toHaveAttribute('aria-pressed', 'true');
    expect(onChecklistChange).toHaveBeenLastCalledWith({
      liga: false,
      telaQuebrada: false,
      chipIncluso: false,
      carregadorIncluso: false,
    });

    await user.click(btnTelaSim);
    expect(btnTelaSim).toHaveAttribute('aria-pressed', 'true');
    expect(onChecklistChange).toHaveBeenLastCalledWith({
      liga: false,
      telaQuebrada: true,
      chipIncluso: false,
      carregadorIncluso: false,
    });

    await user.click(btnChipSim);
    expect(btnChipSim).toHaveAttribute('aria-pressed', 'true');
    expect(onChecklistChange).toHaveBeenLastCalledWith({
      liga: false,
      telaQuebrada: true,
      chipIncluso: true,
      carregadorIncluso: false,
    });

    await user.click(btnCarregadorSim);
    expect(btnCarregadorSim).toHaveAttribute('aria-pressed', 'true');
    expect(onChecklistChange).toHaveBeenLastCalledWith({
      liga: false,
      telaQuebrada: true,
      chipIncluso: true,
      carregadorIncluso: true,
    });

    const campoObservacoes = screen.getByLabelText(/observações físicas da entrada/i);
    await user.type(campoObservacoes, 'Riscos leves na lateral');
    expect(campoObservacoes).toHaveValue('Riscos leves na lateral');
    expect(onObservacoesChange).toHaveBeenLastCalledWith('Riscos leves na lateral');
  });

  it('deve permitir marcar testes funcionais de som, lanterna e conector de carga (OS-13)', async () => {
    const user = userEvent.setup();
    const onChecklistChange = vi.fn();

    render(<WrapperChecklist onChecklistChange={onChecklistChange} />);

    await user.click(screen.getByRole('button', { name: 'Som / Alto-falante: OK' }));
    await user.click(screen.getByRole('button', { name: 'Lanterna / Flash: Defeito' }));
    await user.click(screen.getByRole('button', { name: 'Conector de carga: Não testado' }));

    expect(onChecklistChange).toHaveBeenLastCalledWith(
      expect.objectContaining({
        somAltoFalante: 'OK',
        lanternaFlash: 'DEFEITO',
        conectorCarga: 'NAO_TESTADO',
      })
    );
  });
});
