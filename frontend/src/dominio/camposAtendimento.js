import { ESPECIALIDADES, MODALIDADES, PRIORIDADES, TIPOS_CIRURGIA } from './enums.js'

const opcoes = (lista, texto = (x) => x.nome) => Object.fromEntries(lista.map((x) => [x.id, texto(x)]))
const eh = (...m) => (v) => m.includes(v.tipo)

export function profissionaisCompativeis(profissionais, v) {
  const regra = {
    ROTINA: (p) => p.tipo === 'CLINICO_GERAL',
    ESPECIALIZADA: (p) => p.tipo === 'ESPECIALISTA' && p.especialidade === v.especialidade,
    CIRURGICO: (p) => p.tipo === 'CIRURGIAO',
    EMERGENCIA: (p) => p.tipo !== 'CIRURGIAO',
  }[v.tipo]
  return regra ? profissionais.filter(regra) : []
}
export const camposAtendimento = (pacientes, profissionais) => [
  { nome: 'tipo', rotulo: 'Modalidade', opcoes: MODALIDADES, obrigatorio: true, limpa: ['profissionalId', 'especialidade'] },
  { nome: 'pacienteId', rotulo: 'Paciente', opcoes: opcoes(pacientes), obrigatorio: true, referencia: true },
  { nome: 'especialidade', rotulo: 'Especialidade solicitada', opcoes: ESPECIALIDADES, obrigatorio: true, limpa: ['profissionalId'], visivel: eh('ESPECIALIZADA') },
  { nome: 'profissionalId', rotulo: 'Profissional responsável', obrigatorio: true, referencia: true, opcoes: (v) => opcoes(profissionaisCompativeis(profissionais, v)) },
  { nome: 'data', rotulo: 'Data', tipo: 'date', obrigatorio: true },
  { nome: 'horario', rotulo: 'Horário', tipo: 'time', obrigatorio: true },
  { nome: 'dataHoraFim', rotulo: 'Data e horário de término', tipo: 'datetime-local', obrigatorio: true },
  { nome: 'salaCirurgica', rotulo: 'Código da sala cirúrgica', obrigatorio: true, visivel: eh('CIRURGICO') },
  { nome: 'prioridade', rotulo: 'Classificação de prioridade', opcoes: PRIORIDADES, obrigatorio: true, visivel: eh('EMERGENCIA') },
  { nome: 'motivo', rotulo: 'Motivo da consulta', tipo: 'textarea', obrigatorio: true, visivel: eh('ROTINA', 'ESPECIALIZADA') },
  { nome: 'descricao', rotulo: 'Descrição do procedimento', tipo: 'textarea', obrigatorio: true, visivel: eh('CIRURGICO') },
  { nome: 'tipoCirurgia', rotulo: 'Tipo de cirurgia', opcoes: TIPOS_CIRURGIA, obrigatorio: true, visivel: eh('CIRURGICO') },
  { nome: 'observacoesPreOperatorias', rotulo: 'Observações pré-operatórias', tipo: 'textarea', visivel: eh('CIRURGICO') },
]
