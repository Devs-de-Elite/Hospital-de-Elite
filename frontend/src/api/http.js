const BASE = import.meta.env?.VITE_API_URL ?? '/api'

export class ErroApi extends Error {
  constructor(mensagem, status, campos = []) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }
}

const PADRAO = {
  400: 'Dados inválidos.',
  404: 'Registro ou rota não encontrada.',
  409: 'Conflito com uma regra de negócio.',
  422: 'Operação não permitida.',
  500: 'Erro interno no servidor (veja o stack trace no console do Spring).',
}

function lerErro(corpo, status) {
  const mensagem = corpo?.mensagem || corpo?.message || corpo?.detail || corpo?.erro || PADRAO[status] || corpo?.error || `Erro ${status}`
  const lista = corpo?.campos || corpo?.errors || corpo?.fieldErrors || []
  const campos = Array.isArray(lista)
    ? lista.map((e) => (typeof e === 'string' ? e : `${e.campo || e.field}: ${e.mensagem || e.defaultMessage || e.message}`))
    : Object.entries(lista).map(([campo, msg]) => `${campo}: ${msg}`)
  return new ErroApi(mensagem, status, campos)
}

export async function http(caminho, { metodo = 'GET', corpo, params } = {}) {
  const query = new URLSearchParams(
    Object.entries(params || {}).filter(([, v]) => v !== '' && v != null),
  ).toString()
  let resposta
  try {
    resposta = await fetch(`${BASE}${caminho}${query ? `?${query}` : ''}`, {
      method: metodo,
      headers: corpo ? { 'Content-Type': 'application/json' } : undefined,
      body: corpo ? JSON.stringify(corpo) : undefined,
    })
  } catch {
    throw new ErroApi('Não foi possível conectar à API. Verifique se o Spring Boot está rodando.', 0)
  }
  const texto = await resposta.text()
  let dados = null
  try { dados = texto ? JSON.parse(texto) : null } catch { dados = { mensagem: resposta.ok ? 'Resposta não é JSON.' : '' } }
  if (!resposta.ok) throw lerErro(dados, resposta.status)
  return dados
}
