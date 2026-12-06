export const CATEGORIAS = { CLINICO_GERAL: 'Clínico geral', ESPECIALISTA: 'Especialista', CIRURGIAO: 'Cirurgião' }
export const ESPECIALIDADES = {
  CARDIOLOGIA: 'Cardiologia', NEUROLOGIA: 'Neurologia', ORTOPEDIA: 'Ortopedia', PEDIATRIA: 'Pediatria',
  DERMATOLOGIA: 'Dermatologia', GINECOLOGIA: 'Ginecologia', OFTALMOLOGIA: 'Oftalmologia',
  ENDOCRINOLOGIA: 'Endocrinologia', PSIQUIATRIA: 'Psiquiatria', UROLOGIA: 'Urologia',
}
export const MODALIDADES = {
  ROTINA: 'Consulta de rotina',
  ESPECIALIZADA: 'Consulta especializada',
  EMERGENCIA: 'Emergência',
  CIRURGICO: 'Procedimento cirúrgico',
}
export const STATUS = {
  AGENDADA: 'Agendada',
  CONFIRMADA: 'Confirmada',
  EM_ATENDIMENTO: 'Em atendimento',
  CONCLUIDA: 'Concluída',
  CANCELADA: 'Cancelada',
  NAO_COMPARECEU: 'Não compareceu',
}
export const PRIORIDADES = { CRITICA: 'Crítica', ALTA: 'Alta', MODERADA: 'Moderada', BAIXA: 'Baixa' }
export const TIPOS_CIRURGIA = { ELETIVA: 'Eletiva', URGENCIA: 'Urgência', EMERGENCIA: 'Emergência' }
export const TIPOS_QUARTO = { ENFERMARIA: 'Enfermaria', APARTAMENTO: 'Apartamento', UTI: 'UTI' }
export function transicoes({ modalidade, status }) {
  if (modalidade === 'CIRURGICO') {
    return { AGENDADA: ['EM_ATENDIMENTO', 'CANCELADA'], EM_ATENDIMENTO: ['CONCLUIDA', 'CANCELADA'] }[status] ?? []
  }
  if (modalidade === 'EMERGENCIA' && status === 'AGENDADA') return ['EM_ATENDIMENTO', 'CANCELADA', 'NAO_COMPARECEU']
  return {
    AGENDADA: ['CONFIRMADA', 'CANCELADA', 'NAO_COMPARECEU'],
    CONFIRMADA: ['EM_ATENDIMENTO', 'CANCELADA', 'NAO_COMPARECEU'],
    EM_ATENDIMENTO: ['CONCLUIDA'],
  }[status] ?? []
}
export const ACOES = { CONFIRMADA: 'Confirmar', EM_ATENDIMENTO: 'Iniciar', CONCLUIDA: 'Concluir', CANCELADA: 'Cancelar', NAO_COMPARECEU: 'Não compareceu' }
export const CONFIRMACAO = { CANCELADA: 'Cancelar este atendimento?', NAO_COMPARECEU: 'Registrar que o paciente não compareceu?' }