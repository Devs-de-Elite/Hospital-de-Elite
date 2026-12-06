import { useState } from 'react'
import * as api from '../api/servicos.js'
import { Cabecalho, Entrada, Erro } from '../componentes/ui.jsx'
import { MODALIDADES } from '../dominio/enums.js'
import { contarPor, filtrar, noPeriodo, porCampo } from '../dominio/filtros.js'
import { ocupacao } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

function Barras({ titulo, valores, rotulos = {} }) {
  const itens = Object.entries(valores).sort((a, b) => b[1] - a[1])
  const maximo = Math.max(1, ...itens.map(([, v]) => v))
  return (
    <section className="cartao">
      <h2>{titulo}</h2>
      {!itens.length && <p className="vazio">Sem dados no período.</p>}
      {itens.map(([k, v]) => (
        <div className="barra" key={k}>
          <span>{rotulos[k] ?? k}</span><div><i style={{ width: `${(v / maximo) * 100}%` }} /></div><b>{v}</b>
        </div>
      ))}
    </section>
  )
}

export default function Painel() {
  const [inicio, setInicio] = useState('')
  const [fim, setFim] = useState('')
  const dados = useDados({ atendimentos: api.atendimentos.listar, quartos: api.quartos.listar, internacoes: api.internacoes.listar })
  const { atendimentos, quartos, internacoes } = dados.dados

  const periodo = filtrar(atendimentos, noPeriodo('data', inicio, fim))
  const consultasRealizadas = filtrar(
    periodo, (a) => ['ROTINA', 'ESPECIALIZADA'].includes(a.modalidade), porCampo('status', 'CONCLUIDA'),
  ).length
  const disponiveis = quartos.filter((q) => ocupacao(q, internacoes) < q.capacidadeMax).length

  return (
    <>
      <Cabecalho titulo="Indicadores" />
      <Erro erro={dados.erro} />
      <div className="filtros">
        <Entrada rotulo="Início do período" tipo="date" valor={inicio} aoMudar={setInicio} />
        <Entrada rotulo="Fim do período" tipo="date" valor={fim} aoMudar={setFim} />
      </div>
      <div className="numeros">
        <div className="cartao"><b>{consultasRealizadas}</b>Consultas realizadas</div>
        <div className="cartao"><b>{disponiveis}</b>Quartos disponíveis</div>
        <div className="cartao"><b>{quartos.length - disponiveis}</b>Quartos ocupados</div>
      </div>
      <Barras titulo="Atendimentos por modalidade" valores={contarPor(periodo, (a) => a.modalidade)} rotulos={MODALIDADES} />
      <Barras titulo="Atendimentos por profissional" valores={contarPor(periodo, (a) => a.profissionalResponsavel?.nome ?? `#${a.profissionalId}`)} />
    </>
  )
}
