export function normalizarImei(valor) {
  return String(valor || '').replace(/[\s.-]/g, '').trim();
}

export function validarImeiLuhn(valor) {
  const imei = normalizarImei(valor);
  if (!/^[0-9]{15}$/.test(imei)) {
    return false;
  }
  let soma = 0;
  for (let i = 0; i < 15; i += 1) {
    let digito = Number(imei[i]);
    if (i % 2 === 1) {
      digito *= 2;
      if (digito > 9) digito -= 9;
    }
    soma += digito;
  }
  return soma % 10 === 0;
}
