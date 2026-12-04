import { describe, it, expect } from 'vitest';
import { normalizarImei, validarImeiLuhn } from './imei';

describe('imei utils (CLI-05)', () => {
  it('deve validar IMEI com 15 digitos validos pelo algoritmo de Luhn', () => {
    expect(validarImeiLuhn('356938035643809')).toBe(true);
    expect(validarImeiLuhn('35-693803-564380-9')).toBe(true);
    expect(normalizarImei('35-693803-564380-9')).toBe('356938035643809');
  });

  it('deve rejeitar IMEI com digito verificador invalido ou tamanho incorreto', () => {
    expect(validarImeiLuhn('356938035643800')).toBe(false);
    expect(validarImeiLuhn('12345')).toBe(false);
    expect(validarImeiLuhn('35693803564380A')).toBe(false);
    expect(validarImeiLuhn('')).toBe(false);
  });
});
