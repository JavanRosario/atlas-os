const formatadorBrl = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
});

/**
 * Formata um valor numérico para exibição em moeda brasileira (ex.: "R$ 280,00").
 */
export function formatarMoedaExibicao(numero) {
  const valorNumerico = typeof numero === 'number' ? numero : Number(numero);
  const valorSeguro = Number.isFinite(valorNumerico) ? valorNumerico : 0;
  return formatadorBrl.format(valorSeguro).replace(/\u00a0/g, ' ');
}

/**
 * Aplica máscara monetária BRL em tempo real interpretando os dígitos como centavos.
 * Ex.: "28000" -> "R$ 280,00", "" -> "R$ 0,00".
 */
export function formatarMoedaInput(valorBruto) {
  if (valorBruto === null || valorBruto === undefined || valorBruto === '') {
    return formatarMoedaExibicao(0);
  }
  const digitos = String(valorBruto).replace(/\D/g, '');
  if (!digitos) {
    return formatarMoedaExibicao(0);
  }
  const digitosLimitados = digitos.slice(0, 13);
  const centavos = Number(digitosLimitados);
  const valor = Number.isFinite(centavos) ? centavos / 100 : 0;
  return formatarMoedaExibicao(valor);
}

/**
 * Converte uma string monetária BRL (ou número) em Number decimal com 2 casas.
 * Ex.: "R$ 1.250,00" -> 1250, "R$ 280,50" -> 280.5.
 */
export function parsearMoedaParaNumero(valorFormatado) {
  if (typeof valorFormatado === 'number') {
    if (!Number.isFinite(valorFormatado)) return 0;
    const arredondado = Math.round(valorFormatado * 100) / 100;
    return Object.is(arredondado, -0) ? 0 : arredondado;
  }

  if (valorFormatado === null || valorFormatado === undefined) {
    return 0;
  }

  const texto = String(valorFormatado).trim();
  if (!texto) {
    return 0;
  }

  const negativo = texto.includes('-');
  const normalizado = texto.includes(',')
    ? texto.replace(/[^\d,]/g, '').replace(',', '.')
    : texto.replace(/[^\d.]/g, '');

  const numero = Number.parseFloat(normalizado);
  if (!Number.isFinite(numero)) {
    return 0;
  }

  const arredondado = Math.round(numero * 100) / 100;
  if (arredondado === 0) return 0;
  return negativo ? -arredondado : arredondado;
}
