import { useState } from 'react'
import * as api from '../api/servicos.js'
import Cadastro from '../componentes/Cadastro.jsx'
import { Escolha, Selo } from '../componentes/ui.jsx'
import { TIPOS_QUARTO } from '../dominio/enums.js'
import { filtrar, ordenar, porTexto } from '../dominio/filtros.js'
import { ocupacao } from '../dominio/formato.js'
import { useDados } from '../hooks/useDados.js'

const campos = [
  { nome: 'numero', rotulo: 'Número de identificação', tipo: 'number', min: 1, obrigatorio: true },
  { nome: 'andar', rotulo: 'Andar', tipo: 'number', obrigatorio: true },
  { nome: 'capacidadeMax', rotulo: 'Capacidade máxima', tipo: 'number', min: 1, obrigatorio: true },
  { nome: 'tipo', rotulo: 'Tipo de quarto', opcoes: TIPOS_QUARTO, obrigatorio: true },
]

export default function Quartos() {
  const dados = useDados({ quartos: api.quartos.listar, internacoes: api.internacoes.listar, disponiveis: api.quartos.disponiveis })
  const { quartos, internacoes, disponiveis } = dados.dados
  const [filtro, setFiltro] = useState('')
  const comVaga = new Set(disponiveis.map((q) => q.id))
  const porVaga = (q) => !filtro || (filtro === 'VAGA') === comVaga.has(q.id)
  const linhas = ordenar(filtrar(quartos, porVaga), porTexto((q) => String(q.numero).padStart(6, '0')))

  return (
    <Cadastro
      titulo="Quartos" singular="quarto" api={api.quartos} dados={dados} linhas={linhas} campos={campos}
      filtros={<Escolha rotulo="Disponibilidade" valor={filtro} aoMudar={setFiltro} opcoes={{ VAGA: 'Disponíveis para internação', LOTADO: 'Sem vagas' }} />}
      colunas={[
        { titulo: 'Número', valor: (q) => q.numero },
        { titulo: 'Andar', valor: (q) => q.andar },
        { titulo: 'Tipo', valor: (q) => TIPOS_QUARTO[q.tipo] ?? q.tipo },
        { titulo: 'Ocupação', valor: (q) => <><meter min="0" max={q.capacidadeMax} value={ocupacao(q, internacoes)} /> {ocupacao(q, internacoes)}/{q.capacidadeMax}</> },
        { titulo: 'Situação', valor: (q) => (comVaga.has(q.id) ? <Selo tipo="CONCLUIDA">Disponível</Selo> : <Selo tipo="CRITICA">Ocupado</Selo>) },
      ]}
    />
  )
}
