import { useState } from 'react'
import * as api from '../api/servicos.js'
import Cadastro from '../componentes/Cadastro.jsx'
import { Entrada } from '../componentes/ui.jsx'
import { contem, filtrar, ordenar, porTexto } from '../dominio/filtros.js'
import { data } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

const campos = [
  { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
  { nome: 'cpf', rotulo: 'CPF', obrigatorio: true, padrao: '\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}', dica: '11 dígitos' },
  { nome: 'dataNascimento', rotulo: 'Data de nascimento', tipo: 'date', obrigatorio: true },
  { nome: 'telefone', rotulo: 'Telefone', obrigatorio: true },
  { nome: 'email', rotulo: 'E-mail', tipo: 'email', obrigatorio: true },
  { nome: 'endereco', rotulo: 'Endereço', obrigatorio: true },
]

export default function Pacientes() {
  const dados = useDados({ pacientes: api.pacientes.listar })
  const [busca, setBusca] = useState('')
  const linhas = ordenar(filtrar(dados.dados.pacientes, contem(['nome', 'cpf'], busca)), porTexto((p) => p.nome))

  return (
    <Cadastro
      titulo="Pacientes" singular="paciente" api={api.pacientes} dados={dados} linhas={linhas} campos={campos}
      filtros={<Entrada rotulo="Buscar por nome ou CPF" valor={busca} aoMudar={setBusca} />}
      colunas={[
        { titulo: 'Nome', valor: (p) => p.nome },
        { titulo: 'CPF', valor: (p) => p.cpf },
        { titulo: 'Nascimento', valor: (p) => data(p.dataNascimento) },
        { titulo: 'Contato', valor: (p) => <>{p.telefone}<br /><small>{p.email}</small></> },
      ]}
      acoesLinha={(p) => <a className="botao" href={`#/historico/${p.id}`}>Histórico</a>}
    />
  )
}
