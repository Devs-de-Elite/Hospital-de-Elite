import { useEffect, useState } from 'react'

export function Cabecalho({ titulo, children }) {
  return <header className="cabecalho"><h1>{titulo}</h1><div className="acoes">{children}</div></header>
}

export function Erro({ erro }) {
  if (!erro) return null
  return (
    <div className="erro" role="alert">
      <strong>{erro.message}</strong>
      {erro.campos?.length > 0 && <ul>{erro.campos.map((c) => <li key={c}>{c}</li>)}</ul>}
    </div>
  )
}

export function Selo({ tipo, children }) {
  return <span className={`selo ${tipo || ''}`}>{children}</span>
}

export function Tabela({ colunas, linhas, carregando, vazio = 'Nenhum registro encontrado.' }) {
  if (carregando && !linhas.length) return <p className="vazio">Carregando…</p>
  if (!linhas.length) return <p className="vazio">{vazio}</p>
  return (
    <div className="tabela">
      <table>
        <thead><tr>{colunas.map((c) => <th key={c.titulo}>{c.titulo}</th>)}</tr></thead>
        <tbody>
          {linhas.map((l) => <tr key={l.id}>{colunas.map((c) => <td key={c.titulo}>{c.valor(l)}</td>)}</tr>)}
        </tbody>
      </table>
    </div>
  )
}

export function Escolha({ rotulo, valor, aoMudar, opcoes, todos = 'Todos' }) {
  return (
    <label className="campo">
      <span>{rotulo}</span>
      <select value={valor} onChange={(e) => aoMudar(e.target.value)}>
        <option value="">{todos}</option>
        {Object.entries(opcoes).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
      </select>
    </label>
  )
}

export function Entrada({ rotulo, valor, aoMudar, tipo = 'text' }) {
  return (
    <label className="campo"><span>{rotulo}</span><input type={tipo} value={valor} onChange={(e) => aoMudar(e.target.value)} /></label>
  )
}

export const opcoesDe = (lista, texto = (x) => x.nome) => Object.fromEntries(lista.map((x) => [x.id, texto(x)]))

export function Formulario({ titulo, campos, inicial = {}, aoSalvar, aoFechar }) {
  const [valores, setValores] = useState(inicial)
  const [erro, setErro] = useState(null)
  const [salvando, setSalvando] = useState(false)

  useEffect(() => {
    const tecla = (e) => e.key === 'Escape' && aoFechar()
    window.addEventListener('keydown', tecla)
    return () => window.removeEventListener('keydown', tecla)
  }, [aoFechar])

  const visiveis = campos.filter((c) => !c.visivel || c.visivel(valores))

  async function enviar(e) {
    e.preventDefault()
    setSalvando(true)
    setErro(null)
    try {
      const corpo = Object.fromEntries(visiveis.map((c) => {
        const v = valores[c.nome]
        if (v === '' || v == null) return [c.nome, null]
        return [c.nome, c.tipo === 'number' || c.numerico ? Number(v) : v]
      }))
      await aoSalvar(corpo)
      aoFechar()
    } catch (err) {
      setErro(err)
      setSalvando(false)
    }
  }

  const mudar = (campo, v) =>
    setValores((atual) => ({ ...atual, [campo.nome]: v, ...Object.fromEntries((campo.limpa || []).map((n) => [n, ''])) }))

  return (
    <div className="fundo">
      <form className="modal" onSubmit={enviar} role="dialog" aria-modal="true" aria-label={titulo}>
        <h2>{titulo}</h2>
        <Erro erro={erro} />
        <div className="grade">
          {visiveis.map((c) => {
            const props = {
              name: c.nome,
              required: c.obrigatorio,
              value: valores[c.nome] ?? '',
              onChange: (e) => mudar(c, e.target.value),
            }
            const opcoes = typeof c.opcoes === 'function' ? c.opcoes(valores) : c.opcoes
            return (
              <label key={c.nome} className={`campo ${c.tipo === 'textarea' ? 'largo' : ''}`}>
                <span>{c.rotulo}{c.obrigatorio && ' *'}</span>
                {opcoes ? (
                  <select {...props}>
                    <option value="">{Object.keys(opcoes).length ? 'Selecione…' : 'Nenhuma opção disponível'}</option>
                    {Object.entries(opcoes).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
                  </select>
                ) : c.tipo === 'textarea' ? <textarea rows="3" {...props} /> : (
                  <input type={c.tipo || 'text'} min={c.min} pattern={c.padrao} title={c.dica} {...props} />
                )}
              </label>
            )
          })}
        </div>
        <div className="acoes fim">
          <button type="button" className="secundario" onClick={aoFechar}>Fechar</button>
          <button disabled={salvando}>{salvando ? 'Salvando…' : 'Salvar'}</button>
        </div>
      </form>
    </div>
  )
}
