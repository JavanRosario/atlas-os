import { describe, it, expect } from 'vitest';
import { formatarMoedaExibicao, formatarMoedaInput, parsearMoedaParaNumero } from './moeda';

describe('Utilitário moeda (FRONT-18)', () => {
  describe('formatarMoedaInput', () => {
    it('deve formatar dígitos interpretando centavos para BRL', () => {
      expect(formatarMoedaInput('28000')).toBe('R$ 280,00');
      expect(formatarMoedaInput('125000')).toBe('R$ 1.250,00');
      expect(formatarMoedaInput('5')).toBe('R$ 0,05');
      expect(formatarMoedaInput('99')).toBe('R$ 0,99');
    });

    it('deve ignorar caracteres não numéricos e tratar vazio como R$ 0,00', () => {
      expect(formatarMoedaInput('')).toBe('R$ 0,00');
      expect(formatarMoedaInput(null)).toBe('R$ 0,00');
      expect(formatarMoedaInput(undefined)).toBe('R$ 0,00');
      expect(formatarMoedaInput('abc')).toBe('R$ 0,00');
      expect(formatarMoedaInput('R$ 1.250,50')).toBe('R$ 1.250,50');
    });
  });

  describe('parsearMoedaParaNumero', () => {
    it('deve converter string monetária BRL formatada para Number com 2 casas', () => {
      expect(parsearMoedaParaNumero('R$ 1.250,00')).toBe(1250);
      expect(parsearMoedaParaNumero('R$ 280,55')).toBe(280.55);
      expect(parsearMoedaParaNumero('R$ 0,00')).toBe(0);
      expect(parsearMoedaParaNumero('-R$ 50,25')).toBe(-50.25);
    });

    it('deve aceitar números e entradas vazias com segurança', () => {
      expect(parsearMoedaParaNumero(280)).toBe(280);
      expect(parsearMoedaParaNumero(1250.5)).toBe(1250.5);
      expect(parsearMoedaParaNumero(1250.005)).toBe(1250.01);
      expect(parsearMoedaParaNumero('')).toBe(0);
      expect(parsearMoedaParaNumero(null)).toBe(0);
      expect(parsearMoedaParaNumero(Number.NaN)).toBe(0);
    });
  });

  describe('formatarMoedaExibicao', () => {
    it('deve formatar números para exibição em pt-BR com espaço padrão', () => {
      expect(formatarMoedaExibicao(280)).toBe('R$ 280,00');
      expect(formatarMoedaExibicao(1250.5)).toBe('R$ 1.250,50');
      expect(formatarMoedaExibicao(0)).toBe('R$ 0,00');
      expect(formatarMoedaExibicao(null)).toBe('R$ 0,00');
      expect(formatarMoedaExibicao(-30.5)).toBe('-R$ 30,50');
    });
  });
});
