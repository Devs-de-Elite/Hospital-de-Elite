import { useState } from 'react'
import * as api from '../api/servicos.js'
import Cadastro from '../componentes/Cadastro.jsx'
import { Entrada, Erro, Escolha, Selo, Tabela } from '../componentes/ui.jsx'
import { CATEGORIAS, ESPECIALIDADES, STATUS, TIPOS_CIRURGIA } from '../dominio/enums.js'
import { filtrar, ordenar, porCampo, porTexto } from '../dominio/filtros.js'
import { data, nomePor } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

const ESPECIALIDADES_CIRURGICAS = { CIRURGIA_GERAL: 'Cirurgia geral', ...ESPECIALIDADES }
const ESPECIALIDADES_CADASTRO = { CLINICA_GERAL: 'Clínica geral', ...ESPECIALIDADES_CIRURGICAS }

const campos = [
  { nome: 'tipo', rotulo: 'Categoria', opcoes: CATEGORIAS, obrigatorio: true, limpa: ['especialidade', 'atuacaoCirurgica'] },
  { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
  { nome: 'registroProfissional', rotulo: 'Registro profissional (CRM)', obrigatorio: true },
  { nome: 'especialidade', rotulo: 'Especialidade', opcoes: (v) => v.tipo === 'CIRURGIAO' ? ESPECIALIDADES_CIRURGICAS : ESPECIALIDADES, obrigatorio: true, visivel: (v) => v.tipo === 'ESPECIALISTA' || v.tipo === 'CIRURGIAO' },
  { nome: 'atuacaoCirurgica', rotulo: 'Atuação cirúrgica', obrigatorio: true, visivel: (v) => v.tipo === 'CIRURGIAO' },
  { nome: 'telefone', rotulo: 'Telefone', obrigatorio: true },
  { nome: 'email', rotulo: 'E-mail', tipo: 'email', obrigatorio: true },
]

export default function Profissionais() {
  const dados = useDados({
    profissionais: api.profissionais.listar,
    atendimentos: api.atendimentos.listar,
    pacientes: api.pacientes.listar,
  })
  const { profissionais, atendimentos, pacientes } = dados.dados
  const [categoria, setCategoria] = useState('')
  const [especialidade, setEspecialidade] = useState('')
  const [dia, setDia] = useState('')
  const [hora, setHora] = useState('')
  const [cirurgiao, setCirurgiao] = useState(null)
  const [procedimentos, setProcedimentos] = useState([])
  const [erro, setErro] = useState(null)

  const ENCERRADOS = ['CANCELADA', 'CONCLUIDA', 'NAO_COMPARECEU']
  const instante = Date.parse(`${dia}T${hora}`)
  const livre = (p) => !dia || !hora || !atendimentos.some((a) => {
    if (String(a.profissionalId) !== String(p.id) || ENCERRADOS.includes(a.status)) return false
    const inicio = Date.parse(a.dataHora)
    return instante === inicio || (instante > inicio && instante < Date.parse(a.dataHoraFim))
  })

  const linhas = ordenar(
    filtrar(profissionais, porCampo('tipo', categoria), porCampo('especialidade', especialidade), livre),
    porTexto((p) => p.nome),
  )

  async function verProcedimentos(p) {
    setErro(null)
    try { setProcedimentos(await api.profissionais.procedimentos(p.id)); setCirurgiao(p) } catch (e) { setErro(e) }
  }

  return (
    <>
      <Erro erro={erro} />
      <Cadastro
        titulo="Profissionais da saúde" singular="profissional" api={api.profissionais} dados={dados} linhas={linhas} campos={campos}
        filtros={<>
          <Escolha rotulo="Categoria" valor={categoria} aoMudar={setCategoria} opcoes={CATEGORIAS} />
          <Escolha rotulo="Especialidade" valor={especialidade} aoMudar={setEspecialidade} opcoes={ESPECIALIDADES_CADASTRO} todos="Todas" />
          <Entrada rotulo="Livre em" tipo="date" valor={dia} aoMudar={setDia} />
          <Entrada rotulo="Às" tipo="time" valor={hora} aoMudar={setHora} />
        </>}
        colunas={[
          { titulo: 'Nome', valor: (p) => p.nome },
          { titulo: 'Registro', valor: (p) => p.registroProfissional },
          { titulo: 'Categoria', valor: (p) => <Selo>{CATEGORIAS[p.tipo] ?? p.tipo}</Selo> },
          { titulo: 'Especialidade', valor: (p) => [ESPECIALIDADES_CADASTRO[p.especialidade], p.atuacaoCirurgica].filter(Boolean).join(' · ') || '-' },
          { titulo: 'Contato', valor: (p) => <>{p.telefone}<br /><small>{p.email}</small></> },
          { titulo: 'Disponível', valor: (p) => (p.disponivel ? 'Sim' : 'Não') },
        ]}
        acoesLinha={(p) => p.tipo === 'CIRURGIAO' && <button className="secundario" onClick={() => verProcedimentos(p)}>Procedimentos</button>}
      />
      {cirurgiao && (
        <section>
          <div className="cabecalho">
            <h2>Procedimentos realizados por {cirurgiao.nome}</h2>
            <button className="secundario" onClick={() => setCirurgiao(null)}>Ocultar</button>
          </div>
          <Tabela linhas={procedimentos} colunas={[
            { titulo: 'Data', valor: (a) => data(a.data) },
            { titulo: 'Paciente', valor: (a) => nomePor(pacientes, a.pacienteId) },
            { titulo: 'Descrição', valor: (a) => a.descricao },
            { titulo: 'Tipo', valor: (a) => TIPOS_CIRURGIA[a.tipoCirurgia] ?? a.tipoCirurgia },
            { titulo: 'Situação', valor: (a) => STATUS[a.status] ?? a.status },
          ]} vazio="Nenhum procedimento concluído." />
        </section>
      )}
    </>
  )
}
