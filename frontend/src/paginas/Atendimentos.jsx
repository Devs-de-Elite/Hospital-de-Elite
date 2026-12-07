import { useState } from 'react'
import * as api from '../api/servicos.js'
import AcoesAtendimento from '../componentes/AcoesAtendimento.jsx'
import { Cabecalho, Entrada, Erro, Escolha, Formulario, Selo, Tabela, opcoesDe } from '../componentes/ui.jsx'
import { camposAtendimento } from '../dominio/camposAtendimento.js'
import { ESPECIALIDADES, MODALIDADES, PRIORIDADES, STATUS, TIPOS_CIRURGIA } from '../dominio/enums.js'
import { filtrar, noPeriodo, ordenar, porCampo, porTexto } from '../dominio/filtros.js'
import { data, dataHora, nomePor } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

const ORDENS = { recentes: 'Mais recentes', antigos: 'Mais antigos', paciente: 'Paciente (A–Z)' }

export function Detalhes({ a }) {
  return (
    <>
      {a.motivo || a.descricao || '—'}
      <small className="bloco">
        {a.especialidade && `Especialidade: ${ESPECIALIDADES[a.especialidade] ?? a.especialidade}. `}
        {a.prioridade && `Prioridade: ${PRIORIDADES[a.prioridade] ?? a.prioridade}. `}
        {a.tipoCirurgia && `Tipo: ${TIPOS_CIRURGIA[a.tipoCirurgia] ?? a.tipoCirurgia}. `}
        {a.salaCirurgica && `Sala: ${a.salaCirurgica}. `}
        {a.dataHoraFim && `Término previsto: ${dataHora(a.dataHoraFim)}. `}
        {a.dataHoraEfetiva && `Início efetivo: ${dataHora(a.dataHoraEfetiva)}. `}
        {a.observacoes && `Obs.: ${a.observacoes} `}
        {a.observacoesPreOperatorias && `Pré-op.: ${a.observacoesPreOperatorias} `}
        {a.observacoesPosOperatorias && `Pós-op.: ${a.observacoesPosOperatorias}`}
      </small>
    </>
  )
}

export default function Atendimentos() {
  const [f, setF] = useState({ pacienteId: '', profissionalId: '', status: '', modalidade: '', inicio: '', fim: '' })
  const [ordem, setOrdem] = useState('recentes')
  const [novo, setNovo] = useState(null)
  const [encaminhando, setEncaminhando] = useState(null)
  const [erroAcao, setErroAcao] = useState(null)
  const mudar = (campo) => (v) => setF((x) => ({ ...x, [campo]: v }))

  const dados = useDados({
    atendimentos: () => api.atendimentos.filtrar({ pacienteId: f.pacienteId, profissionalId: f.profissionalId, situacao: f.status }),
    pacientes: api.pacientes.listar,
    profissionais: api.profissionais.listar,
  }, [f.pacienteId, f.profissionalId, f.status])
  const { atendimentos, pacientes, profissionais } = dados.dados

  const quando = (a) => `${a.data} ${a.horario}`
  const comparador = {
    recentes: (a, b) => porTexto(quando)(b, a),
    antigos: porTexto(quando),
    paciente: porTexto((a) => nomePor(pacientes, a.pacienteId)),
  }[ordem]
  const linhas = ordenar(filtrar(
    atendimentos,
    porCampo('modalidade', f.modalidade), noPeriodo('data', f.inicio, f.fim),
  ), comparador)


  return (
    <>
      <Cabecalho titulo="Atendimentos"><button onClick={() => setNovo({})}>Agendar atendimento</button></Cabecalho>
      <Erro erro={dados.erro} />
      <Erro erro={erroAcao} />
      <div className="filtros">
        <Escolha rotulo="Paciente" valor={f.pacienteId} aoMudar={mudar('pacienteId')} opcoes={opcoesDe(pacientes)} />
        <Escolha rotulo="Profissional" valor={f.profissionalId} aoMudar={mudar('profissionalId')} opcoes={opcoesDe(profissionais)} />
        <Escolha rotulo="Situação" valor={f.status} aoMudar={mudar('status')} opcoes={STATUS} todos="Todas" />
        <Escolha rotulo="Modalidade" valor={f.modalidade} aoMudar={mudar('modalidade')} opcoes={MODALIDADES} todos="Todas" />
        <Entrada rotulo="De" tipo="date" valor={f.inicio} aoMudar={mudar('inicio')} />
        <Entrada rotulo="Até" tipo="date" valor={f.fim} aoMudar={mudar('fim')} />
        <label className="campo"><span>Ordenar</span>
          <select value={ordem} onChange={(e) => setOrdem(e.target.value)}>
            {Object.entries(ORDENS).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select>
        </label>
      </div>
      <Tabela carregando={dados.carregando} linhas={linhas} colunas={[
        { titulo: 'Data', valor: (a) => <>{data(a.data)}<br /><small>{a.horario}</small></> },
        { titulo: 'Modalidade', valor: (a) => MODALIDADES[a.modalidade] ?? a.modalidade },
        { titulo: 'Paciente', valor: (a) => nomePor(pacientes, a.pacienteId) },
        { titulo: 'Profissional', valor: (a) => nomePor(profissionais, a.profissionalId) },
        { titulo: 'Detalhes', valor: (a) => <Detalhes a={a} /> },
        { titulo: 'Situação', valor: (a) => <Selo tipo={a.status}>{STATUS[a.status] ?? a.status}</Selo> },
        { titulo: 'Ações', valor: (a) => <AcoesAtendimento item={a} recarregar={dados.recarregar} aoErrar={setErroAcao} aoEncaminhar={setEncaminhando} /> },
      ]} />
      {encaminhando && (
        <Formulario
          titulo="Encaminhar para especialista" aoFechar={() => setEncaminhando(null)}
          campos={[{ nome: 'especialidade', rotulo: 'Especialidade', opcoes: ESPECIALIDADES, obrigatorio: true }]}
          aoSalvar={async ({ especialidade }) => {
            // A API escolhe um especialista disponível; abrimos o agendamento já preenchido.
            const esp = await api.profissionais.encaminhar(encaminhando.profissionalId, encaminhando.pacienteId, especialidade)
            setNovo({ tipo: 'ESPECIALIZADA', pacienteId: String(encaminhando.pacienteId), especialidade, profissionalId: String(esp.id) })
          }}
        />
      )}
      {novo && (
        <Formulario
          titulo="Agendar atendimento" inicial={novo} aoFechar={() => setNovo(null)}
          campos={camposAtendimento(pacientes, profissionais)}
          aoSalvar={async (corpo) => { await api.atendimentos.criar(corpo); dados.recarregar() }}
        />
      )}
    </>
  )
}
