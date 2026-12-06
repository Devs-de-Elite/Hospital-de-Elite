import { useState } from 'react'
import * as api from '../api/servicos.js'
import { ACOES, CONFIRMACAO, transicoes } from '../dominio/enums.js'
import { Formulario } from './ui.jsx'

export default function AcoesAtendimento({ item, recarregar, aoErrar, aoEncaminhar }) {
  const [formulario, setFormulario] = useState(null)
  const [ocupado, setOcupado] = useState(false)
  const { modalidade, status } = item

  const podeObservar =
    (modalidade === 'ROTINA' && status === 'CONCLUIDA') ||
    (modalidade === 'ESPECIALIZADA' && ['EM_ATENDIMENTO', 'CONCLUIDA'].includes(status))
  const podeEncaminhar = modalidade === 'ROTINA' && ['EM_ATENDIMENTO', 'CONCLUIDA'].includes(status)

  async function mudar(novo) {
    if (novo === 'CONCLUIDA' && modalidade === 'CIRURGICO') return setFormulario('posOperatorio')
    if (CONFIRMACAO[novo] && !window.confirm(CONFIRMACAO[novo])) return
    setOcupado(true)
    aoErrar(null)
    try { await api.atendimentos.mudarStatus(item.id, novo); await recarregar() } catch (e) { aoErrar(e) }
    setOcupado(false)
  }

  const fechar = () => setFormulario(null)

  return (
    <div className="acoes">
      {transicoes(item).map((s) => (
        <button key={s} disabled={ocupado} className={CONFIRMACAO[s] ? 'perigo' : ''} onClick={() => mudar(s)}>{ACOES[s]}</button>
      ))}
      {podeObservar && <button className="secundario" onClick={() => setFormulario('observacoes')}>Observações</button>}
      {aoEncaminhar && podeEncaminhar && <button className="secundario" onClick={() => aoEncaminhar(item)}>Encaminhar</button>}
      {formulario === 'observacoes' && (
        <Formulario
          titulo="Registrar observações" aoFechar={fechar} inicial={item}
          campos={[{ nome: 'observacoes', rotulo: 'Observações médicas', tipo: 'textarea', obrigatorio: true }]}
          aoSalvar={async (c) => { await api.atendimentos.registrarObservacoes(item, c.observacoes); recarregar() }}
        />
      )}
      {formulario === 'posOperatorio' && (
        <Formulario
          titulo="Concluir procedimento" aoFechar={fechar} inicial={item}
          campos={[{ nome: 'observacoesPosOperatorias', rotulo: 'Observações pós-operatórias', tipo: 'textarea' }]}
          aoSalvar={async (c) => { await api.atendimentos.concluirCirurgia(item.id, c.observacoesPosOperatorias); recarregar() }}
        />
      )}
    </div>
  )
}
