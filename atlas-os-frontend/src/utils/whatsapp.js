export function extrairDigitosTelefone(valor) {
  return String(valor || '').replace(/\D/g, '');
}

export function formatarTelefoneBr(valor) {
  const digitos = extrairDigitosTelefone(valor).slice(0, 11);
  if (digitos.length === 0) return '';
  if (digitos.length <= 2) return `(${digitos}`;
  if (digitos.length <= 6) return `(${digitos.slice(0, 2)}) ${digitos.slice(2)}`;
  if (digitos.length <= 10) {
    return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 6)}-${digitos.slice(6)}`;
  }
  return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 7)}-${digitos.slice(7)}`;
}

export function normalizarNumeroWhatsAppBr(telefone) {
  const digitos = extrairDigitosTelefone(telefone);
  if (digitos.length < 10) return '';
  if (digitos.startsWith('55') && (digitos.length === 12 || digitos.length === 13)) {
    return digitos;
  }
  if (digitos.length === 10 || digitos.length === 11) {
    return `55${digitos}`;
  }
  return digitos;
}

export function montarUrlWhatsApp(telefone, mensagem = '') {
  const numero = normalizarNumeroWhatsAppBr(telefone);
  if (!numero) return '';
  const query = mensagem ? `?text=${encodeURIComponent(mensagem)}` : '';
  return `https://wa.me/${numero}${query}`;
}

export function montarMensagemOsWhatsApp(os, linkAcompanhamento) {
  const aparelho = [os?.marcaAparelho, os?.modeloAparelho].filter(Boolean).join(' ');
  const primeiroNome = os?.nomeCliente ? String(os.nomeCliente).trim().split(/\s+/)[0] : '';
  return `Olá${primeiroNome ? `, ${primeiroNome}` : ''}! Acompanhe sua Ordem de Serviço #${os?.id}${aparelho ? ` (${aparelho})` : ''} pelo link: ${linkAcompanhamento}`;
}
