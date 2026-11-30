# Operações HTTP

| Método | Rota | Status verificados |
|---|---|---|
| DELETE | `/api/disciplinas/{id}` | 204, 409 |
| DELETE | `/api/instituicoes/{id}` | 204, 409 |
| DELETE | `/api/turmas/{id}` | 204, 409 |
| GET | `/api/acompanhamentos` | 200 |
| GET | `/api/acompanhamentos/aluno/{idAluno}` | 200 |
| GET | `/api/acompanhamentos/{id}` | 200 |
| GET | `/api/acompanhamentos/{id}/intervencoes` | 200 |
| GET | `/api/alertas` | 200 |
| GET | `/api/alertas/{id}` | 200 |
| GET | `/api/alunos` | 200, 400 |
| GET | `/api/alunos-responsaveis` | 200 |
| GET | `/api/alunos-responsaveis/{id}` | 200 |
| GET | `/api/alunos/{id}` | 200, 404 |
| GET | `/api/atribuicoes` | 200 |
| GET | `/api/atribuicoes/{id}` | 200 |
| GET | `/api/aulas` | 200 |
| GET | `/api/aulas/{id}` | 200 |
| GET | `/api/avaliacoes` | 200 |
| GET | `/api/avaliacoes/{id}` | 200 |
| GET | `/api/configuracoes-frequencia` | 200 |
| GET | `/api/configuracoes-frequencia/{id}` | 200 |
| GET | `/api/dashboard/direcao` | 200, 403 |
| GET | `/api/dashboard/professor` | 200 |
| GET | `/api/disciplinas` | 200 |
| GET | `/api/disciplinas/{id}` | 200 |
| GET | `/api/frequencias` | 200, 400 |
| GET | `/api/frequencias/aula/{id}` | 200 |
| GET | `/api/frequencias/matricula/{id}` | 200 |
| GET | `/api/frequencias/{id}` | 200 |
| GET | `/api/instituicoes` | 200 |
| GET | `/api/instituicoes/{id}` | 200, 404 |
| GET | `/api/integracoes` | 200 |
| GET | `/api/integracoes/{id}` | 200 |
| GET | `/api/matriculas` | 200 |
| GET | `/api/matriculas/{id}` | 200 |
| GET | `/api/notificacoes` | 200 |
| GET | `/api/notificacoes/fila` | 200 |
| GET | `/api/notificacoes/{id}` | 200 |
| GET | `/api/perfis` | 200 |
| GET | `/api/portal/estudante` | 200 |
| GET | `/api/professores` | 200 |
| GET | `/api/professores/{id}` | 200 |
| GET | `/api/registros-pedagogicos` | 200, 403 |
| GET | `/api/registros-pedagogicos/{id}` | 200 |
| GET | `/api/regras-alerta` | 200 |
| GET | `/api/regras-alerta/{id}` | 200 |
| GET | `/api/relatorios/desempenho` | 200 |
| GET | `/api/relatorios/frequencia` | 200 |
| GET | `/api/responsaveis` | 200 |
| GET | `/api/responsaveis/{id}` | 200 |
| GET | `/api/resultados` | 200 |
| GET | `/api/resultados/{id}` | 200 |
| GET | `/api/sincronizacoes` | 200 |
| GET | `/api/sincronizacoes/{id}` | 200 |
| GET | `/api/status` | 200, 401 |
| GET | `/api/turmas` | 200 |
| GET | `/api/turmas/{id}` | 200 |
| GET | `/api/turmas/{id}/carometro` | 200, 404 |
| GET | `/api/usuarios` | 200 |
| GET | `/api/usuarios/{id}` | 200 |
| PATCH | `/api/acompanhamentos/{id}` | 204 |
| PATCH | `/api/acompanhamentos/{id}/encerrar` | 200 |
| PATCH | `/api/alertas/{id}/acompanhamento` | 204 |
| PATCH | `/api/alertas/{id}/resolver` | 204 |
| PATCH | `/api/notificacoes/{id}/entrega` | 204 |
| PATCH | `/api/notificacoes/{id}/visualizar` | 204 |
| PATCH | `/api/sincronizacoes/{id}/finalizar` | 204 |
| PATCH | `/api/usuarios/{id}/ativo` | 204 |
| PATCH | `/api/usuarios/{id}/perfil` | 204 |
| POST | `/api/acompanhamentos` | 201 |
| POST | `/api/acompanhamentos/{id}/intervencoes` | 201 |
| POST | `/api/alertas/reprocessar` | 204 |
| POST | `/api/alunos` | 201, 400 |
| POST | `/api/alunos-responsaveis` | 201 |
| POST | `/api/atribuicoes` | 201 |
| POST | `/api/aulas` | 201 |
| POST | `/api/auth/login` | 200, 401 |
| POST | `/api/avaliacoes` | 201 |
| POST | `/api/configuracoes-frequencia` | 201 |
| POST | `/api/disciplinas` | 201 |
| POST | `/api/frequencias` | 201, 400, 409 |
| POST | `/api/frequencias/lote` | 201, 400 |
| POST | `/api/instituicoes` | 201 |
| POST | `/api/integracoes` | 201 |
| POST | `/api/matriculas` | 201, 404 |
| POST | `/api/professores` | 201 |
| POST | `/api/registros-pedagogicos` | 201 |
| POST | `/api/regras-alerta` | 201 |
| POST | `/api/responsaveis` | 201 |
| POST | `/api/resultados` | 201, 400, 409 |
| POST | `/api/resultados/lote` | 201 |
| POST | `/api/sincronizacoes` | 201 |
| POST | `/api/turmas` | 201 |
| POST | `/api/usuarios` | 201, 403, 409 |
| POST | `/api/usuarios/vinculos` | 201 |
| PUT | `/api/alunos-responsaveis/{id}` | 200 |
| PUT | `/api/alunos/{id}` | 200 |
| PUT | `/api/configuracoes-frequencia/{id}` | 200 |
| PUT | `/api/disciplinas/{id}` | 200 |
| PUT | `/api/frequencias/{id}` | 200 |
| PUT | `/api/instituicoes/{id}` | 200 |
| PUT | `/api/integracoes/{id}` | 200 |
| PUT | `/api/matriculas/{id}` | 200 |
| PUT | `/api/professores/{id}` | 200 |
| PUT | `/api/regras-alerta/{id}` | 200 |
| PUT | `/api/responsaveis/{id}` | 200 |
| PUT | `/api/resultados/{id}` | 200 |
| PUT | `/api/turmas/{id}` | 200 |
| PUT | `/api/usuarios/{id}` | 200 |
