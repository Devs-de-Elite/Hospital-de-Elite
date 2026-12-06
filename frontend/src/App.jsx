import { useEffect, useState } from 'react'
import Atendimentos from './paginas/Atendimentos.jsx'
import Emergencias from './paginas/Emergencias.jsx'
import Historico from './paginas/Historico.jsx'
import Internacoes from './paginas/Internacoes.jsx'
import Pacientes from './paginas/Pacientes.jsx'
import Painel from './paginas/Painel.jsx'
import Profissionais from './paginas/Profissionais.jsx'
import Quartos from './paginas/Quartos.jsx'

const ROTAS = {
  painel: ['Indicadores', Painel],
  pacientes: ['Pacientes', Pacientes],
  profissionais: ['Profissionais', Profissionais],
  atendimentos: ['Atendimentos', Atendimentos],
  emergencias: ['Emergências', Emergencias],
  internacoes: ['Internações', Internacoes],
  quartos: ['Quartos', Quartos],
  historico: ['Histórico', Historico],
}

export default function App() {
  const [hash, setHash] = useState(window.location.hash)
  useEffect(() => {
    const mudou = () => setHash(window.location.hash)
    window.addEventListener('hashchange', mudou)
    return () => window.removeEventListener('hashchange', mudou)
  }, [])
  const [, rota = 'painel', id] = hash.split('/')
  const atual = ROTAS[rota] ? rota : 'painel'
  const Pagina = ROTAS[atual][1]

  return (
    <div className="app">
      <nav>
        <strong>Sistema Hospitalar</strong>
        {Object.entries(ROTAS).map(([k, [titulo]]) => (
          <a key={k} href={`#/${k}`} aria-current={k === atual ? 'page' : undefined}>{titulo}</a>
        ))}
      </nav>
      <main><Pagina key={atual} id={id} /></main>
    </div>
  )
}
