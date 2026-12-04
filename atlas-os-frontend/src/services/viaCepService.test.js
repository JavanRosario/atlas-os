import { describe, it, expect, vi, beforeEach } from 'vitest';
import { formatarCep, viaCepService } from './viaCepService';

describe('viaCepService (CLI-06)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('deve formatar CEP com hifen corretamente', () => {
    expect(formatarCep('01310100')).toBe('01310-100');
    expect(formatarCep('01310')).toBe('01310');
    expect(formatarCep('01310-100999')).toBe('01310-100');
  });

  it('deve consultar ViaCEP e retornar endereco normalizado', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValueOnce({
      ok: true,
      json: async () => ({
        cep: '01310-100',
        logradouro: 'Avenida Paulista',
        complemento: 'lado ímpar',
        bairro: 'Bela Vista',
        localidade: 'São Paulo',
        uf: 'sp',
      }),
    });

    const endereco = await viaCepService.consultarCep('01310-100');
    expect(endereco).toEqual({
      cep: '01310-100',
      logradouro: 'Avenida Paulista',
      complemento: 'lado ímpar',
      bairro: 'Bela Vista',
      cidade: 'São Paulo',
      uf: 'SP',
    });
  });

  it('deve lancar erro amigavel quando CEP nao for encontrado ou invalido', async () => {
    await expect(viaCepService.consultarCep('123')).rejects.toThrow(/8 dígitos/i);

    vi.spyOn(globalThis, 'fetch').mockResolvedValueOnce({
      ok: true,
      json: async () => ({ erro: true }),
    });
    await expect(viaCepService.consultarCep('99999-999')).rejects.toThrow(/CEP não encontrado/i);
  });
});
