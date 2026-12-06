import { useState } from 'react'
import * as api from '../api/servicos.js'
import AcoesAtendimento from '../componentes/AcoesAtendimento.jsx'
import { Cabecalho, Erro, Formulario, Selo, Tabela } from '../componentes/ui.jsx'
import { camposAtendimento } from '../dominio/camposAtendimento.js'
import { PRIORIDADES, STATUS } from '../dominio/enums.js'
import { filtrar, ordenar, porCampo, porOrdem, porTexto } from '../dominio/filtros.js'
import { data, nomePor } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

const GRUPOS = [
  ['Aguardando avaliação', ['AGENDADA', 'CONFIRMADA']],
  ['Iniciados', ['EM_ATENDIMENTO']],
  ['Concluídos', ['CONCLUIDA']],
  ['Cancelados / não compareceu', ['CANCELADA', 'NAO_COMPARECEU']],
]

export default function Emergencias() {
  const dados = useDados({
    atendimentos: api.atendimentos.listar,
    pacientes: api.pacientes.listar,
    profissionais: api.profissionais.listar,
  })
  const { atendimentos, pacientes, profissionais } = dados.dados
  const [novo, setNovo] = useState(false)
  const [erroAcao, setErroAcao] = useState(null)

  const fila = ordenar(
    filtrar(atendimentos, porCampo('modalidade', 'EMERGENCIA')),
    porOrdem('prioridade', Object.keys(PRIORIDADES)),
    porTexto((a) => a.dataHora),
  )

  const campos = camposAtendimento(pacientes, profissionais)
    .map((c) => (c.nome === 'tipo' ? { ...c, opcoes: { EMERGENCIA: 'Emergência' } } : c))

  return (
    <>
      <Cabecalho titulo="Emergências"><button onClick={() => setNovo(true)}>Registrar emergência</button></Cabecalho>
      <Erro erro={dados.erro} />
      <Erro erro={erroAcao} />
      {GRUPOS.map(([titulo, situacoes]) => {
        const linhas = fila.filter((a) => situacoes.includes(a.status))
        return (
          <section key={titulo}>
            <h2>{titulo} ({linhas.length})</h2>
            <Tabela carregando={dados.carregando} linhas={linhas} colunas={[
              { titulo: 'Prioridade', valor: (a) => <Selo tipo={a.prioridade}>{PRIORIDADES[a.prioridade] ?? a.prioridade}</Selo> },
              { titulo: 'Chegada', valor: (a) => `${data(a.data)} ${a.horario}` },
              { titulo: 'Paciente', valor: (a) => nomePor(pacientes, a.pacienteId) },
              { titulo: 'Profissional', valor: (a) => nomePor(profissionais, a.profissionalId) },
              { titulo: 'Situação', valor: (a) => <Selo tipo={a.status}>{STATUS[a.status]}</Selo> },
              { titulo: 'Ações', valor: (a) => <AcoesAtendimento item={a} recarregar={dados.recarregar} aoErrar={setErroAcao} /> },
            ]} />
          </section>
        )
      })}
      {novo && (
        <Formulario
          titulo="Registrar emergência" inicial={{ tipo: 'EMERGENCIA' }} aoFechar={() => setNovo(false)} campos={campos}
          aoSalvar={async (corpo) => { await api.atendimentos.criar(corpo); dados.recarregar() }}
        />
      )}
    </>
  )
}
