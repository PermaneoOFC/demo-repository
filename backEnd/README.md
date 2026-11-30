# Permaneo · API de permanência escolar

Backend Java 21 do Permaneo para gestão escolar, frequência, notas e acompanhamento pedagógico. O login seleciona uma instituição. Cada consulta e operação escolar usa essa instituição e o perfil vigente do usuário.

## Execução local

Use Java 21, MySQL 8 com suporte a JSON_TABLE e Maven Wrapper (incluído) ou Maven instalado. Para o primeiro build, disponibilize acesso ao Maven Central.

1. Crie um banco vazio de desenvolvimento com charset `utf8mb4` e selecione-o no cliente MySQL. Execute `sql/01-esquema.sql`, `sql/migracoes/01-historico-intervencoes.sql` e `sql/02-exemplo.sql`, nessa ordem. O último script cadastra a Escola Modelo, os cinco perfis e sete regras. Para carregar turmas e aulas demonstrativas, execute também `sql/03-escola-demo.sql`. Execute cada arquivo uma vez na base vazia.
2. Configure uma conta MySQL para o backend com SELECT, INSERT, UPDATE e DELETE no banco escolhido. O Hibernate inicia com `ddl-auto=validate`. Os scripts de desenvolvimento são manuais.
3. Para uma base existente, consulte os metadados usando `sql/conferir.sql`. Confira especialmente `perfil.descricao_perfil`, `alerta.id_regra` e o tipo YEAR. O histórico das intervenções exige uma coluna JSON adicional. A migração é separada para revisão e aprovação da instituição.
4. Configure as variáveis abaixo e inicie o JAR ou use o Maven. Por padrão, a API escuta na porta 8080.

| Variável | Uso |
|---|---|
| DB_URL | JDBC do banco. Exemplo local: `jdbc:mysql://127.0.0.1:3306/permaneo_dev?yearIsDateType=false` |
| DB_USER, DB_PASSWORD | Credenciais da conta MySQL que executa a API |
| JWT_SECRET | Chave aleatória Base64 com pelo menos 32 bytes decodificados |
| JWT_EXPIRATION_MS | Validade do JWT em milissegundos. Padrão 3600000 |
| PORT | Porta HTTP opcional |
| DEV_USER_ID, DEV_INSTITUTION_ID | Identificadores de um vínculo ativo na base isolada, exigidos pelo perfil dev |

No PowerShell, uma chave de sessão pode ser criada com `$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))` no PowerShell 7. A configuração normal usa JWT. Defina `DB_PASSWORD` e os demais segredos pelo ambiente da aplicação.

```powershell
.\mvnw.cmd spring-boot:run
# Desenvolvimento local com vínculo real definido no ambiente
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
# Build e execução do artefato
.\mvnw.cmd package -DskipTests
java -jar target/backEnd-0.0.1-SNAPSHOT.jar
```

No Linux ou macOS, use `./mvnw` no lugar de `.\mvnw.cmd`. O perfil dev vincula o servidor a 127.0.0.1 e aplica as mesmas permissões do usuário cadastrado. Mantenha-o exclusivamente em ambiente isolado. A seleção da identidade é feita ao iniciar a aplicação. Quando prod ou production estiver ativo, a cadeia JWT tem precedência sobre dev. Substitua as credenciais e a chave JWT que estavam no ZIP original antes de conectar uma instância compartilhada.

### Primeiro acesso

Se já existir um administrador ativo, use o e-mail, a senha e o identificador da instituição desse vínculo. Para criar o primeiro administrador na base de desenvolvimento, gere um hash BCrypt localmente. Na raiz do projeto, em PowerShell:

```powershell
.\mvnw.cmd dependency:build-classpath "-Dmdep.outputFile=target/classpath.txt"
java -cp (Get-Content -Raw target/classpath.txt).Trim() ferramentas/GerarHash.java
```

Em uma sessão MySQL de provisionamento, atribua a `@nome`, `@email`, `@hash` e `@cnpj` os valores da conta e da escola. Em seguida, execute `sql/primeiro-administrador.sql`. Use o ID retornado pela consulta final para o login. O administrador da instituição pode cadastrar os demais usuários pela API.

```http
POST /api/auth/login
Content-Type: application/json

{"emailUsuario":"gestao@example.org","senha":"{{senha}}","idInstituicao":1}
```

O retorno inclui `token`, `tipo`, `idUsuario`, `idInstituicao`, `idPerfil` e `nomePerfil`. Envie `Authorization: Bearer {{token}}` nas chamadas seguintes. Um vínculo encerrado, uma conta desativada ou uma troca de perfil invalida o acesso anterior. Para mudar de instituição, faça novo login.

## Contrato HTTP

O catálogo com todos os métodos, URLs e corpos está em **Swagger UI** (`/swagger-ui/index.html`) e **OpenAPI** (`/v3/api-docs`). O arquivo `docs/endpoints.md` lista as operações da versão entregue e a pasta `http/` contém exemplos por módulo. A coleção usa `base`, `token` e identificadores de registros criados na própria instância.

A documentação foi integrada com springdoc-openapi 3.1 para Spring Boot 4.1. [Matriz oficial de compatibilidade](https://springdoc.org/#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot)

As listagens escolares retornam arrays por compatibilidade. Use `page` (início em 0) e `size` (padrão 50, máximo 200). Filtros usuais incluem `idAluno`, `idMatricula`, `idTurma`, `idProfessor`, `idDisciplina`, `prioridade` e `statusAcompanhamento` conforme o recurso. Em registros datados, `inicio` e `fim` são inclusivos e aceitam YYYY-MM-DD. Para paginação determinística, as listagens de entidades ordenam pela chave primária.

```http
POST /api/frequencias
Authorization: Bearer {{token}}
Content-Type: application/json

{"idAula":36,"idMatricula":12,"statusFrequencia":"FALTA","justificativa":"Aguardando contato"}
```

Uma frequência criada retorna 201 e os campos `idFrequencia`, `idAula`, `idMatricula`, `statusFrequencia`, `justificativa`, `registradoPor` e `dataRegistro`. A mesma combinação de aula e matrícula retorna 409. O autor vem da sessão. O lote recebe um array de até 200 entradas para uma aula ou avaliação e confirma todas na mesma transação.

Em uma turma que ainda não recebeu lançamentos, a chamada `GET /api/relatorios/frequencia?idTurma=12` retorna 200 com o seguinte formato:

```json
{"aulasRegistradas":0,"presencas":0,"percentualPresenca":null,"percentualFaltas":null}
```

O carômetro aceita `GET /api/turmas/{id}/carometro`. A coordenação recebe o total de acompanhamentos abertos por estudante. Para docentes, o percentual considera as frequências das próprias atribuições. Os retornos 404 nas buscas por ID também cobrem registros fora do escopo de leitura.

## Regras de negócio

- **Acesso.** A gestão escolar é institucional. Professores consultam as próprias atribuições e lançam dados das turmas e disciplinas que ministram. Estudantes consultam o próprio histórico e as disciplinas de suas turmas. Observações pedagógicas e intervenções têm acesso restrito. A atualização de conta compartilhada exige preservar os vínculos de outras instituições.
- **Frequência.** O denominador é o número de frequências efetivamente registradas. Uma consulta sem lançamentos retorna contagem zero e percentuais nulos. Os status são PRESENTE, FALTA, JUSTIFICADA e FALTA_JUSTIFICADA. O texto da justificativa é livre e a configuração institucional determina se os dois últimos status contam no numerador das faltas.
- **Alertas.** Cada inclusão ou correção reavalia o ano civil da aula e os períodos de alertas existentes que a abrangem. O reprocessamento explícito aceita outro intervalo. O motor bloqueia a linha do estudante no MySQL, agrega os lançamentos, aplica `aulas_minimas` e compara a razão sem arredondamento às regras ativas. Grava a maior faixa observada e a ação recomendada. Faixas anteriores ficam SUPERADO, com data de resolução. Uma faixa reatingida no mesmo período reutiliza o alerta. A resolução manual preserva a decisão institucional. Cada período é independente.
- **Notificações.** O portal exibe título e mensagem ao usuário destinatário. A fila operacional fornece os destinatários habilitados. Uma notificação familiar depende do vínculo, da preferência e da situação do responsável. O canal EMAIL permanece pendente até uma futura integração confirmar a entrega. A rota de entrega registra um retorno informado pelo operador ou adaptador e aceita falhas com mensagem.
- **Notas.** A nota deve estar entre zero e o valor máximo. Para cada aluno, turma e disciplina, o padrão PONTOS calcula `10 × soma(notas) / soma(máximos das avaliações com resultado)`. Se a instituição atribuir o mesmo peso a cada avaliação, configure `permaneo.medias.<idInstituicao>=AVALIACOES` no arquivo externo de propriedades. Nesse caso, a média é dez vezes a média das razões individuais. Avaliações pendentes continuam visíveis no portal sem compor a média.
- **Intervenções.** O responsável por um acompanhamento é um usuário institucional ativo. Os responsáveis familiares têm cadastro próprio. Eventos de abertura, alteração, intervenção e encerramento ficam no histórico do acompanhamento. Alertas só podem ser vinculados a um acompanhamento do mesmo estudante.
- **Integrações.** O cadastro descreve o sistema externo. Um adaptador abre uma sincronização em uma integração ativa e informa encerramento, quantidade e eventual erro. A API persiste o histórico. As conexões de e-mail, SMS, WhatsApp e sistemas acadêmicos dependem de provedores externos.

## Testes

Para JUnit e MockMvc, prepare outra base MySQL exclusiva para testes com o esquema, a migração e os cinco perfis. Defina `TEST_DB_URL`, `TEST_DB_USER` e `TEST_DB_PASSWORD`. As fixtures do JUnit usam transações com rollback. A suíte configura sua própria chave JWT temporária.

```powershell
.\mvnw.cmd test
```

Para os cinco fluxos reais, inicie a API **com JWT** na base de testes. Defina `TEST_API` (exemplo `http://127.0.0.1:8080`), `TEST_ADMIN_EMAIL`, `TEST_ADMIN_PASSWORD` e `TEST_INSTITUTION_ID`, apontando para o administrador da base de testes. Use Python 3.10 ou superior.

```powershell
python testes/fluxos_http.py
```

A suíte cria instituições e dados fictícios com um identificador novo por execução. Os casos HTTP ficam em `evidencias/http.json` ou no diretório definido por `TEST_OUTPUT`. Ela mantém os dados para inspeção. Consulte o relatório de entrega para a execução desta versão.

## Estrutura

O pacote `permaneo.backEnd` contém `config` (Spring e OpenAPI), `security` (JWT, vínculo e sessão), `controller` (HTTP), `dto` (entrada e saída), `service` (transações e negócio), `model` (24 entidades JPA), `repository` (Spring Data JPA e consultas com escopo de acesso) e `exception` (erros HTTP). As consultas de relatório usam JDBC com parâmetros vinculados.
