export const data = (v) => (v ? v.slice(0, 10).split('-').reverse().join('/') : '—')
export const dataHora = (v) => (v ? `${data(v)} ${v.slice(11, 16)}` : '—')
export const hoje = () => new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)
export const nomePor = (lista, id) => lista.find((x) => String(x.id) === String(id))?.nome ?? `#${id ?? '?'}`

export const ocupacao = (quarto, internacoes) =>
  internacoes.filter((i) => String(i.quartoId) === String(quarto.id) && i.situacao === 'ATIVA').length
export const temVaga = (quarto, internacoes) => ocupacao(quarto, internacoes) < quarto.capacidadeMax