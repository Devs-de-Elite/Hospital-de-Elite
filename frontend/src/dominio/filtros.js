export const porCampo = (campo, valor) => (item) => !valor || String(item[campo]) === String(valor)
export const noPeriodo = (campo, inicio, fim) => (item) => {
  const data = item[campo]?.slice(0, 10)
  return (!inicio || data >= inicio) && (!fim || data <= fim)
}
export const contem = (campos, termo) => (item) =>
  !termo || campos.some((c) => String(item[c] ?? '').toLowerCase().includes(termo.toLowerCase()))

export const filtrar = (lista, ...predicados) => lista.filter((item) => predicados.every((p) => p(item)))
export const ordenar = (lista, ...comparadores) =>
  [...lista].sort((a, b) => {
    for (const comparar of comparadores) {
      const r = comparar(a, b)
      if (r) return r
    }
    return 0
  })
export const porTexto = (extrair) => (a, b) => String(extrair(a) ?? '').localeCompare(String(extrair(b) ?? ''))
export const porOrdem = (campo, ordem) => {
  const posicao = (x) => { const i = ordem.indexOf(x[campo]); return i < 0 ? ordem.length : i }
  return (a, b) => posicao(a) - posicao(b)
}
export const contarPor = (lista, chave) =>
  lista.reduce((acc, item) => { const k = chave(item); acc[k] = (acc[k] || 0) + 1; return acc }, {})