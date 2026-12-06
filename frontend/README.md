# Sistema Hospitalar — Front-end (React + Vite)

## Como rodar
Requer Node 20.19+ ou 22.12+.

1. Suba o Spring Boot (porta 8080).
2. `cp .env.example .env` (ajuste `BACKEND_URL` se necessário)
3. `npm install`
4. `npm run dev` e abra http://localhost:5173

O Vite faz proxy de `/api/*` para o back-end (sem CORS em desenvolvimento).
Em produção, sirva sob o mesmo domínio ou defina `VITE_API_URL` e mantenha o `@CrossOrigin`.

## Rotas usadas (src/api/servicos.js)
| Tela | Chamadas |
|---|---|
| Pacientes | GET/POST `/api/pacientes` |
| Profissionais | GET/POST `/api/profissionais` (corpo com `tipo`), GET `/api/profissionais/cirurgioes/{id}/procedimentos`, POST `/api/profissionais/{id}/encaminhamentos?pacienteId&especialidade` |
| Atendimentos / Emergências | GET `/api/atendimentos`, POST `/api/atendimentos?pacienteId&profissionalId` (corpo com `tipo` e `dataHora`), PATCH `/{id}/situacao?novaSituacao=`, PATCH `/{id}/observacoes`, PATCH `/api/consultas/especializadas/{id}/observacoes`, PATCH `/api/procedimentos-cirurgicos/{id}/concluir` |
| Quartos | GET/POST `/api/quartos` |
| Internações | GET `/api/internacoes`, POST `?pacienteId&profissionalId&quartoId`, PATCH `/{id}/alta?dataAlta=AAAA-MM-DD` |

## Calculado no front (o back-end não tem endpoint)
Filtros, ordenação, histórico do paciente, quartos disponíveis e todos os indicadores usam as listas da API
e as funções de `src/dominio/filtros.js`. Não há editar/excluir porque os controllers não têm PUT/DELETE
(o botão aparece sozinho se `atualizar`/`excluir` forem adicionados em `servicos.js`).

## O que o front NÃO garante (precisa estar no back-end)
Conflito de horário do profissional e do paciente, sala cirúrgica, capacidade do quarto e transições de situação.
A tela só mostra o erro devolvido pela API (use o `GlobalExceptionHandler`).
