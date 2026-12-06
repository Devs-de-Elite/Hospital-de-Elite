import { useState } from 'react'
import { Cabecalho, Erro, Formulario, Tabela } from './ui.jsx'

export default function Cadastro({ titulo, singular, api, dados, linhas, colunas, campos, filtros, acoesLinha }) {
  const [edicao, setEdicao] = useState(null)
  const [erroAcao, setErroAcao] = useState(null)

  async function excluir(item) {
    if (!window.confirm(`Excluir ${singular} ${item.nome ?? item.numero}?`)) return
    setErroAcao(null)
    try { await api.excluir(item.id); dados.recarregar() } catch (e) { setErroAcao(e) }
  }

  const salvar = async (corpo) => {
    if (edicao.id != null) await api.atualizar(edicao.id, { ...corpo, id: edicao.id })
    else await api.criar(corpo)
    dados.recarregar()
  }

  return (
    <>
      <Cabecalho titulo={titulo}><button onClick={() => setEdicao({})}>Cadastrar {singular}</button></Cabecalho>
      <Erro erro={dados.erro} />
      <Erro erro={erroAcao} />
      {filtros && <div className="filtros">{filtros}</div>}
      <Tabela
        carregando={dados.carregando}
        linhas={linhas}
        colunas={[...colunas, {
          titulo: 'Ações',
          valor: (l) => (
            <div className="acoes">
              {acoesLinha?.(l)}
              {api.atualizar && <button className="secundario" onClick={() => setEdicao(l)}>Editar</button>}
              {api.excluir && <button className="perigo" onClick={() => excluir(l)}>Excluir</button>}
            </div>
          ),
        }]}
      />
      {edicao && (
        <Formulario
          titulo={edicao.id != null ? `Editar ${singular}` : `Cadastrar ${singular}`}
          campos={campos} inicial={edicao} aoSalvar={salvar} aoFechar={() => setEdicao(null)}
        />
      )}
    </>
  )
}
