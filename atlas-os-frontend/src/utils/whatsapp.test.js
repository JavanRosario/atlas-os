import { describe, it, expect } from 'vitest';
import {
  formatarTelefoneBr,
  montarMensagemOsWhatsApp,
  montarUrlWhatsApp,
  normalizarNumeroWhatsAppBr,
} from './whatsapp';

describe('whatsapp utils (PORTAL-04)', () => {
  it('deve formatar telefone celular e fixo brasileiro corretamente', () => {
    expect(formatarTelefoneBr('11988887777')).toBe('(11) 98888-7777');
    expect(formatarTelefoneBr('1133334444')).toBe('(11) 3333-4444');
    expect(formatarTelefoneBr('')).toBe('');
  });

  it('deve normalizar numero brasileiro com DDI 55 e rejeitar invalidos', () => {
    expect(normalizarNumeroWhatsAppBr('(11) 98888-7777')).toBe('5511988887777');
    expect(normalizarNumeroWhatsAppBr('5511988887777')).toBe('5511988887777');
    expect(normalizarNumeroWhatsAppBr('11999')).toBe('');
    expect(normalizarNumeroWhatsAppBr('')).toBe('');
  });

  it('deve montar url wa.me com mensagem codificada da OS', () => {
    const msg = montarMensagemOsWhatsApp(
      { id: 42, nomeCliente: 'João Pedro', marcaAparelho: 'Apple', modeloAparelho: 'iPhone 15' },
      'https://app.atlasos.com.br/acompanhar/uuid-42'
    );
    const url = montarUrlWhatsApp('(11) 99999-0000', msg);
    expect(url.startsWith('https://wa.me/5511999990000?text=')).toBe(true);
    expect(decodeURIComponent(url)).toContain('Olá, João!');
    expect(decodeURIComponent(url)).toContain('#42 (Apple iPhone 15)');
    expect(decodeURIComponent(url)).toContain('/acompanhar/uuid-42');
  });
});
