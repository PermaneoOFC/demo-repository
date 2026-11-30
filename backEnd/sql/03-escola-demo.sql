SET @escola = (SELECT id_instituicao FROM instituicao WHERE cnpj_instituicao='12.345.678/0001-90');

INSERT INTO professor
(id_instituicao, codigo_externo, nome, email, especialidade, ativo)
VALUES
(@escola, 'PROF001', 'Mariana Costa', 'mariana.costa@escolamodelo.com', 'Matemática', 1),
(@escola, 'PROF002', 'Ricardo Almeida', 'ricardo.almeida@escolamodelo.com', 'Língua Portuguesa', 1),
(@escola, 'PROF003', 'Fernanda Oliveira', 'fernanda.oliveira@escolamodelo.com', 'História', 1);

INSERT INTO aluno
(id_instituicao, codigo_externo, nome, data_nascimento, email, ativo)
VALUES
(@escola, 'ALU001', 'Lucas Mendes', '2010-03-15', 'lucas.mendes@email.com', 1),
(@escola, 'ALU002', 'Ana Clara Souza', '2010-07-22', 'ana.souza@email.com', 1),
(@escola, 'ALU003', 'Pedro Henrique Lima', '2010-01-09', 'pedro.lima@email.com', 1),
(@escola, 'ALU004', 'Beatriz Santos', '2010-11-30', 'beatriz.santos@email.com', 1),
(@escola, 'ALU005', 'Gabriel Ferreira', '2010-05-18', 'gabriel.ferreira@email.com', 1),

(@escola, 'ALU006', 'Mariana Ribeiro', '2009-02-12', 'mariana.ribeiro@email.com', 1),
(@escola, 'ALU007', 'Rafael Carvalho', '2009-08-25', 'rafael.carvalho@email.com', 1),
(@escola, 'ALU008', 'Isabela Martins', '2009-04-03', 'isabela.martins@email.com', 1),
(@escola, 'ALU009', 'Felipe Rodrigues', '2009-09-14', 'felipe.rodrigues@email.com', 1),
(@escola, 'ALU010', 'Camila Gomes', '2009-12-06', 'camila.gomes@email.com', 1),

(@escola, 'ALU011', 'Bruno Nascimento', '2008-06-20', 'bruno.nascimento@email.com', 1),
(@escola, 'ALU012', 'Larissa Araújo', '2008-10-11', 'larissa.araujo@email.com', 1),
(@escola, 'ALU013', 'Matheus Barbosa', '2008-01-27', 'matheus.barbosa@email.com', 1),
(@escola, 'ALU014', 'Sofia Fernandes', '2008-07-08', 'sofia.fernandes@email.com', 1),
(@escola, 'ALU015', 'Gustavo Rocha', '2008-03-19', 'gustavo.rocha@email.com', 1);

INSERT INTO turma
(id_instituicao, nome_turma, ano_letivo, turno, serie, ativa)
VALUES
(@escola, '1º Ano A', 2026, 'Manhã', '1º Ensino Médio', 1),
(@escola, '2º Ano A', 2026, 'Manhã', '2º Ensino Médio', 1),
(@escola, '3º Ano A', 2026, 'Manhã', '3º Ensino Médio', 1);

INSERT INTO disciplina
(id_instituicao, nome_disciplina, descricao)
VALUES
(@escola, 'Matemática', 'Matemática do Ensino Médio'),
(@escola, 'Língua Portuguesa', 'Gramática, interpretação e produção textual'),
(@escola, 'História', 'História geral e do Brasil'),
(@escola, 'Geografia', 'Geografia física e humana'),
(@escola, 'Biologia', 'Ciências biológicas');

INSERT INTO matricula(id_aluno,id_turma,data_matricula,status_matricula)
SELECT a.id_aluno,t.id_turma,'2026-02-02','ATIVA'
FROM aluno a JOIN turma t ON t.id_instituicao=a.id_instituicao AND t.ano_letivo=2026
AND t.nome_turma=CASE WHEN a.codigo_externo BETWEEN 'ALU001' AND 'ALU005' THEN '1º Ano A'
WHEN a.codigo_externo BETWEEN 'ALU006' AND 'ALU010' THEN '2º Ano A' ELSE '3º Ano A' END
WHERE a.id_instituicao=@escola AND a.codigo_externo BETWEEN 'ALU001' AND 'ALU015';

INSERT INTO turma_professor(id_professor,id_turma,id_disciplina,data_atribuicao)
SELECT p.id_professor,t.id_turma,d.id_disciplina,'2026-02-02' FROM professor p
JOIN turma t ON t.id_instituicao=p.id_instituicao AND t.ano_letivo=2026
JOIN disciplina d ON d.id_instituicao=p.id_instituicao AND d.nome_disciplina=p.especialidade
WHERE p.id_instituicao=@escola AND p.codigo_externo IN ('PROF001','PROF002','PROF003');

INSERT INTO aula(id_turma_professor,data_aula,numero_aula,conteudo)
WITH RECURSIVE numeros(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM numeros WHERE n<20)
SELECT tp.id_turma_professor,DATE_ADD('2026-10-05',INTERVAL (n-1+FLOOR((n-1)/5)*2) DAY),n,d.descricao
FROM numeros JOIN turma_professor tp ON TRUE JOIN disciplina d USING(id_disciplina)
JOIN turma t USING(id_turma) WHERE t.id_instituicao=@escola AND t.ano_letivo=2026
AND d.nome_disciplina=ELT(MOD(n-1,3)+1,'Matemática','Língua Portuguesa','História');

INSERT INTO frequencia(id_aula,id_matricula,status_frequencia)
SELECT au.id_aula,m.id_matricula,CASE WHEN al.codigo_externo IN ('ALU001','ALU006') AND MOD(au.numero_aula,4)=0
THEN 'FALTA' ELSE 'PRESENTE' END
FROM aula au JOIN turma_professor tp USING(id_turma_professor) JOIN matricula m USING(id_turma)
JOIN aluno al USING(id_aluno) WHERE al.id_instituicao=@escola AND al.codigo_externo BETWEEN 'ALU001' AND 'ALU015';
