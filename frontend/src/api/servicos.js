import { http } from './http.js'
import * as ad from './adaptadores.js'

const listar = (rota, adaptar = (x) => x) => async (params) =>
  ad.comoLista(await http(rota, { params })).map(adaptar)

const post = (rota, corpo, params) => http(rota, { metodo: 'POST', corpo, params })
const patch = (rota, params, corpo) => http(rota, { metodo: 'PATCH', params, corpo })

export const pacientes = {
  listar: listar('/pacientes'),
  criar: (corpo) => post('/pacientes', corpo),
}

export const profissionais = {
  listar: listar('/profissionais', ad.profissional),
  criar: (corpo) => post('/profissionais', corpo),
  procedimentos: async (cirurgiaoId) =>
    ad.comoLista(await http(`/profissionais/cirurgioes/${cirurgiaoId}/procedimentos`)).map(ad.atendimento),
  encaminhar: (clinicoId, pacienteId, especialidade) =>
    post(`/profissionais/${clinicoId}/encaminhamentos`, undefined, { pacienteId, especialidade }),
}

export const quartos = {
  listar: listar('/quartos'),
  criar: (corpo) => post('/quartos', corpo),
  disponiveis: listar('/quartos/disponiveis'),
  ocupacao: (id) => http(`/quartos/${id}/ocupacao`),
}

export const atendimentos = {
  listar: listar('/atendimentos', ad.atendimento),
  filtrar: listar('/atendimentos/filtrados', ad.atendimento),
  emergencias: listar('/atendimentos/emergencias', ad.atendimento),
  criar: ({ pacienteId, profissionalId, data, horario, ...resto }) =>
    post('/atendimentos', { ...resto, dataHora: `${data}T${horario}:00` }, { pacienteId, profissionalId }),
  mudarStatus: (id, novaSituacao) => patch(`/atendimentos/${id}/situacao`, { novaSituacao }),
  registrarObservacoes: (a, observacoes) =>
    patch(
      a.modalidade === 'ESPECIALIZADA' ? `/consultas/especializadas/${a.id}/observacoes` : `/atendimentos/${a.id}/observacoes`,
      undefined,
      { observacoes },
    ),
  concluirCirurgia: (id, observacoesPosOperatorias) =>
    patch(`/procedimentos-cirurgicos/${id}/concluir`, { observacoesPosOperatorias }),
}

export const indicadores = { consultar: (params) => http('/indicadores', { params }) }

export const internacoes = {
  listar: listar('/internacoes', ad.internacao),
  criar: ({ pacienteId, profissionalId, quartoId, ...corpo }) => post('/internacoes', corpo, { pacienteId, profissionalId, quartoId }),
  darAlta: (id, dataAlta) => patch(`/internacoes/${id}/alta`, { dataAlta }),
}
