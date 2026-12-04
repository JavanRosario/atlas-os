export function formatarCep(valor) {
  const digitos = String(valor || '').replace(/\D/g, '').slice(0, 8);
  if (digitos.length <= 5) return digitos;
  return `${digitos.slice(0, 5)}-${digitos.slice(5)}`;
}

export const viaCepService = {
  async consultarCep(cepBruto) {
    const digitos = String(cepBruto || '').replace(/\D/g, '');
    if (digitos.length !== 8) {
      throw new Error('Informe um CEP com 8 dígitos.');
    }

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 6000);

    try {
      const resposta = await fetch(`https://viacep.com.br/ws/${digitos}/json/`, {
        signal: controller.signal,
      });
      if (!resposta.ok) {
        throw new Error('Não foi possível consultar o CEP no momento.');
      }
      const dados = await resposta.json();
      if (dados?.erro) {
        throw new Error('CEP não encontrado.');
      }
      return {
        cep: formatarCep(dados.cep || digitos),
        logradouro: dados.logradouro || '',
        complemento: dados.complemento || '',
        bairro: dados.bairro || '',
        cidade: dados.localidade || '',
        uf: (dados.uf || '').toUpperCase(),
      };
    } catch (error) {
      if (error?.name === 'AbortError') {
        throw new Error('Tempo esgotado ao consultar o ViaCEP.');
      }
      throw error;
    } finally {
      clearTimeout(timer);
    }
  },
};
