import * as api from '../api/servicos.js'
import { Cabecalho, Erro, Escolha, Selo, Tabela, opcoesDe } from '../componentes/ui.jsx'
import { MODALIDADES, STATUS } from '../dominio/enums.js'
import { filtrar, ordenar, porCampo, porTexto } from '../dominio/filtros.js'
import { data, nomePor } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'
import { Detalhes } from './Atendimentos.jsx'

export default function Historico({ id = '' }) {
  const dados = useDados({
    pacientes: api.pacientes.listar,
    profissionais: api.profissionais.listar,
    quartos: api.quartos.listar,
    atendimentos: () => id ? api.atendimentos.filtrar({ pacienteId: id }) : [],
    internacoes: api.internacoes.listar,
  }, [id])
  const { pacientes, profissionais, quartos, atendimentos, internacoes } = dados.dados
  const paciente = pacientes.find((p) => String(p.id) === id)
  const consultas = ordenar(atendimentos, (a, b) => porTexto((x) => `${x.data} ${x.horario}`)(b, a))
  const estadias = ordenar(filtrar(internacoes, porCampo('pacienteId', id)), (a, b) => porTexto((x) => x.dataEntrada)(b, a))

  return (
    <>
      <Cabecalho titulo="Histórico médico" />
      <Erro erro={dados.erro} />
      <div className="filtros">
        <Escolha rotulo="Paciente" valor={id} todos="Selecione um paciente" opcoes={opcoesDe(pacientes)}
          aoMudar={(v) => { window.location.hash = v ? `/historico/${v}` : '/historico' }} />
      </div>
      {id && paciente && (
        <p className="cartao">
          <strong>{paciente.nome}</strong><br />
          CPF {paciente.cpf} · Nascimento {data(paciente.dataNascimento)}<br />
          {paciente.telefone} · {paciente.email}<br />{paciente.endereco}
        </p>
      )}
      {id && (
        <>
          <h2>Consultas e procedimentos</h2>
          <Tabela carregando={dados.carregando} linhas={consultas} colunas={[
            { titulo: 'Data', valor: (a) => `${data(a.data)} ${a.horario}` },
            { titulo: 'Modalidade', valor: (a) => MODALIDADES[a.modalidade] ?? a.modalidade },
            { titulo: 'Profissional', valor: (a) => nomePor(profissionais, a.profissionalId) },
            { titulo: 'Informações registradas', valor: (a) => <Detalhes a={a} /> },
            { titulo: 'Situação', valor: (a) => <Selo tipo={a.status}>{STATUS[a.status] ?? a.status}</Selo> },
          ]} />
          <h2>Internações</h2>
          <Tabela carregando={dados.carregando} linhas={estadias} colunas={[
            { titulo: 'Entrada', valor: (i) => data(i.dataEntrada) },
            { titulo: 'Saída', valor: (i) => (i.dataAlta ? data(i.dataAlta) : 'Internado') },
            { titulo: 'Quarto', valor: (i) => quartos.find((q) => String(q.id) === String(i.quartoId))?.numero ?? i.quartoId },
            { titulo: 'Responsável', valor: (i) => nomePor(profissionais, i.profissionalId) },
            { titulo: 'Observações', valor: (i) => i.observacoes },
          ]} />
        </>
      )}
    </>
  )
}
