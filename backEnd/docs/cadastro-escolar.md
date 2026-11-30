# Gestão institucional de estudantes e turmas

A API usa o JWT institucional existente. Toda operação de escrita exige ADMINISTRADOR, DIRETOR ou COORDENADOR; leituras continuam com escopo de instituição e perfil. A demonstração pública não concede acesso às operações institucionais.

## Migração sem excluir dados

Execute `sql/migracoes/02-cadastros-escolares.sql` uma vez após as migrações anteriores e antes do novo JAR. Verifique backups e o esquema atual antes da execução. Ela acrescenta telefone e foto ao aluno, capacidade/sala/professor responsável à turma, retira a restrição que impedia nova passagem pela mesma turma e cria índice de matrícula. Matrículas e histórico existentes permanecem.

Defina `FRONTEND_ORIGIN=https://permaneo-ofc.vercel.app` no backend. Configure `VITE_API_BASE_URL` no build do frontend com a URL HTTPS da API, sem o sufixo `/api`. Nunca use segredo ou JWT em variáveis VITE_. A interface solicita o login institucional e conserva o token apenas na memória da aba.

## Operações

- `POST /api/cadastros/alunos`: cria aluno, matrícula ativa e responsável com vínculo na mesma transação. Exige `nome`, `numeroMatricula`, `idTurma`, `dataIngresso`, `nomeResponsavel`, `contatoResponsavel`; aceita `dataNascimento`, `email`, `telefone`, `idUsuario` de conta estudantil preexistente. Duplicidade de número por instituição retorna conflito.
- `PUT /api/alunos/{id}/foto`: upload autenticado JPEG, PNG ou WebP de até 1 MB; `GET /api/alunos/{id}/foto` exige permissão de leitura. A foto não recebe URL pública.
- `POST /api/matriculas/{id}/transferencias` com `{ "idTurma": 2 }`: encerra o vínculo anterior como TRANSFERIDA e cria nova matrícula ATIVA.
- `PATCH /api/matriculas/{id}/inativar`: altera o status sem apagar notas, frequência ou registros.
- `DELETE /api/turmas/{id}`: arquiva marcando `ativa=false`, sem apagar a turma.
- `GET/POST/PUT /api/alunos`, `/api/turmas`, `/api/matriculas`: demais operações mantidas.

A matrícula nova não recebe registros inventados. O portal do estudante só vê o próprio histórico quando uma conta ALUNO ativa foi vinculada por `idUsuario` validado na mesma instituição.

## Antes da produção

O frontend atualmente mantém várias visões demonstrativas com dados fictícios. O painel institucional desta entrega consulta a API; a migração de Carômetro, frequência, notas, intervenções e relatórios para a API requer integração separada. Execute testes da API contra MySQL 8.4 isolado e verifique os fluxos ponta a ponta após provisionar o serviço e as variáveis de ambiente. Não habilite o cadastro público até concluir essa validação.
