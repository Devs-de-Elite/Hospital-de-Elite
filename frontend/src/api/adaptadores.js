export const comoLista = (r) => (Array.isArray(r) ? r : r?.content ?? [])

export const atendimento = (a) => ({
  ...a,
  modalidade: a.tipo,
  status: a.situacao,
  pacienteId: a.paciente?.id ?? null,
  profissionalId: a.profissionalResponsavel?.id ?? null,
  data: a.dataHora?.slice(0, 10) ?? '',
  horario: a.dataHora?.slice(11, 16) ?? '',
})

export const profissional = (p) => ({ ...p, categoria: p.tipo })

export const internacao = (i) => ({
  ...i,
  pacienteId: i.paciente?.id ?? null,
  profissionalId: i.profissionalResponsavel?.id ?? null,
  quartoId: i.quarto?.id ?? null,
})
