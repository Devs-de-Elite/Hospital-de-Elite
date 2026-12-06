import { useState } from 'react'
import * as api from '../api/servicos.js'
import { Cabecalho, Erro, Escolha, Formulario, Selo, Tabela, opcoesDe } from '../componentes/ui.jsx'
import { TIPOS_QUARTO } from '../dominio/enums.js'
import { filtrar, ordenar, porCampo, porTexto } from '../dominio/filtros.js'
import { data, hoje, nomePor, ocupacao, temVaga } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

export default function Internacoes() {
  const dados = useDados({
    internacoes: api.internacoes.listar,
    pacientes: api.pacientes.listar,
    profissionais: api.profissionais.listar,
    quartos: api.quartos.listar,
  })
  const { internacoes, pacientes, profissionais, quartos } = dados.dados
  const [paciente, setPaciente] = useState('')
  const [situacao, setSituacao] = useState('')
  const [nova, setNova] = useState(false)
  const [alta, setAlta] = useState(null)

  const numero = (id) => quartos.find((q) => String(q.id) === String(id))?.numero ?? `#${id}`
  const disponiveis = quartos.filter((q) => temVaga(q, internacoes))
  const linhas = ordenar(
    filtrar(internacoes, porCampo('pacienteId', paciente), porCampo('situacao', situacao)),
    (a, b) => porTexto((i) => i.dataEntrada)(b, a),
  )

  const campos = [
    { nome: 'pacienteId', rotulo: 'Paciente', opcoes: opcoesDe(pacientes), obrigatorio: true, referencia: true },
    { nome: 'profissionalId', rotulo: 'Profissional responsável', opcoes: opcoesDe(profissionais), obrigatorio: true, referencia: true },
    {
      nome: 'quartoId', rotulo: 'Quarto com vaga', obrigatorio: true, referencia: true,
      opcoes: opcoesDe(disponiveis, (q) =>
        `Quarto ${q.numero} · ${TIPOS_QUARTO[q.tipo] ?? q.tipo} · ${q.andar}º andar (${q.capacidadeMax - ocupacao(q, internacoes)} vaga(s))`),
    },
    { nome: 'dataEntrada', rotulo: 'Data de entrada', tipo: 'date', obrigatorio: true },
    { nome: 'dataPrevistaAlta', rotulo: 'Data prevista de alta', tipo: 'date', obrigatorio: true },
    { nome: 'observacoes', rotulo: 'Observações', tipo: 'textarea' },
  ]

  return (
    <>
      <Cabecalho titulo="Internações"><button onClick={() => setNova(true)}>Internar paciente</button></Cabecalho>
      <Erro erro={dados.erro} />
      <div className="filtros">
        <Escolha rotulo="Paciente" valor={paciente} aoMudar={setPaciente} opcoes={opcoesDe(pacientes)} />
        <Escolha rotulo="Situação" valor={situacao} aoMudar={setSituacao} opcoes={{ ATIVA: 'Internado', ALTA: 'Com alta' }} todos="Todas" />
      </div>
      <Tabela carregando={dados.carregando} linhas={linhas} colunas={[
        { titulo: 'Paciente', valor: (i) => nomePor(pacientes, i.pacienteId) },
        { titulo: 'Responsável', valor: (i) => nomePor(profissionais, i.profissionalId) },
        { titulo: 'Quarto', valor: (i) => numero(i.quartoId) },
        { titulo: 'Entrada', valor: (i) => data(i.dataEntrada) },
        { titulo: 'Previsão de alta', valor: (i) => data(i.dataPrevistaAlta) },
        { titulo: 'Saída', valor: (i) => data(i.dataAlta) },
        { titulo: 'Observações', valor: (i) => i.observacoes },
        { titulo: 'Situação', valor: (i) => (i.situacao === 'ALTA'
          ? <Selo tipo="CONCLUIDA">Com alta</Selo>
          : <button onClick={() => setAlta(i)}>Dar alta</button>) },
      ]} />
      {nova && (
        <Formulario titulo="Internar paciente" campos={campos} inicial={{ dataEntrada: hoje() }} aoFechar={() => setNova(false)}
          aoSalvar={async (corpo) => { await api.internacoes.criar(corpo); dados.recarregar() }} />
      )}
      {alta && (
        <Formulario titulo="Registrar alta" aoFechar={() => setAlta(null)} inicial={{ dataAlta: hoje() }}
          campos={[{ nome: 'dataAlta', rotulo: 'Data de alta', tipo: 'date', obrigatorio: true, min: alta.dataEntrada }]}
          aoSalvar={async (corpo) => { await api.internacoes.darAlta(alta.id, corpo.dataAlta); dados.recarregar() }} />
      )}
    </>
  )
}
