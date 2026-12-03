-- Executado uma única vez pela imagem MySQL, na criação da base de demonstração.
USE `permaneo_demo`;
SET NAMES utf8mb4;

-- Execute em uma base vazia de desenvolvimento previamente selecionada.
create table instituicao (
id_instituicao int auto_increment primary key,
nome_instituicao varchar(150) not null,
cnpj_instituicao varchar(18) unique not null,
email_instituicao varchar(150) not null,
telefone_instituicao varchar(20) not null,
data_cadastro_instituicao datetime default current_timestamp
);

create table perfil (
 id_perfil int auto_increment primary key,
 nome_perfil varchar(50) not null unique,
 descricao_perfil varchar(250)
 );

create table usuario(
id_usuario int auto_increment primary key,
nome_usuario varchar(150) not null,
email_usuario varchar(150) not null unique,
senha_hash varchar(255) not null,
ativo boolean default true,
data_cadastro_usuario datetime default current_timestamp
);

CREATE TABLE usuario_instituicao (
    id_usuario_instituicao INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_instituicao INT NOT NULL,
    id_perfil INT NOT NULL,
    data_vinculo DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ui_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario),

    CONSTRAINT fk_ui_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT fk_ui_perfil
        FOREIGN KEY (id_perfil)
        REFERENCES perfil(id_perfil),

    CONSTRAINT uq_usuario_instituicao
        UNIQUE (id_usuario, id_instituicao)
);

CREATE TABLE aluno (
    id_aluno INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    id_usuario INT UNIQUE,
    codigo_externo VARCHAR(100),
    nome VARCHAR(150) NOT NULL,
    data_nascimento DATE,
    email VARCHAR(150),
    ativo BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_aluno_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT fk_aluno_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
        ON DELETE SET NULL,

    CONSTRAINT uq_aluno_codigo
        UNIQUE (id_instituicao, codigo_externo)
);

CREATE TABLE professor (
    id_professor INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    id_usuario INT UNIQUE,
    codigo_externo VARCHAR(100),
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    especialidade VARCHAR(100),
    ativo BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_professor_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT fk_professor_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
        ON DELETE SET NULL,

    CONSTRAINT uq_professor_codigo
        UNIQUE (id_instituicao, codigo_externo)
);

CREATE TABLE turma (
    id_turma INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    nome_turma VARCHAR(100) NOT NULL,
    ano_letivo YEAR NOT NULL,
    turno VARCHAR(30),
    serie VARCHAR(50),
    ativa BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_turma_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT uq_turma
        UNIQUE (id_instituicao, nome_turma, ano_letivo)
);

CREATE TABLE disciplina (
    id_disciplina INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    nome_disciplina VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),

    CONSTRAINT fk_disciplina_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT uq_disciplina
        UNIQUE (id_instituicao, nome_disciplina)
);

CREATE TABLE matricula (
    id_matricula INT AUTO_INCREMENT PRIMARY KEY,
    id_aluno INT NOT NULL,
    id_turma INT NOT NULL,
    data_matricula DATE NOT NULL,
    status_matricula VARCHAR(30) DEFAULT 'ATIVA',

    CONSTRAINT fk_matricula_aluno
        FOREIGN KEY (id_aluno)
        REFERENCES aluno(id_aluno),

    CONSTRAINT fk_matricula_turma
        FOREIGN KEY (id_turma)
        REFERENCES turma(id_turma),

    CONSTRAINT uq_aluno_turma
        UNIQUE (id_aluno, id_turma)
);

CREATE TABLE turma_professor (
    id_turma_professor INT AUTO_INCREMENT PRIMARY KEY,
    id_professor INT NOT NULL,
    id_turma INT NOT NULL,
    id_disciplina INT NOT NULL,
    data_atribuicao DATE,

    CONSTRAINT fk_tp_professor
        FOREIGN KEY (id_professor)
        REFERENCES professor(id_professor),

    CONSTRAINT fk_tp_turma
        FOREIGN KEY (id_turma)
        REFERENCES turma(id_turma),

    CONSTRAINT fk_tp_disciplina
        FOREIGN KEY (id_disciplina)
        REFERENCES disciplina(id_disciplina),

    CONSTRAINT uq_turma_professor_disciplina
        UNIQUE (id_professor, id_turma, id_disciplina)
);

CREATE TABLE aula (
    id_aula INT AUTO_INCREMENT PRIMARY KEY,
    id_turma_professor INT NOT NULL,
    data_aula DATE NOT NULL,
    numero_aula INT,
    conteudo VARCHAR(255),
    observacao TEXT,

    CONSTRAINT fk_aula_turma_professor
        FOREIGN KEY (id_turma_professor)
        REFERENCES turma_professor(id_turma_professor)
);

CREATE TABLE frequencia (
    id_frequencia INT AUTO_INCREMENT PRIMARY KEY,
    id_aula INT NOT NULL,
    id_matricula INT NOT NULL,
    status_frequencia VARCHAR(20) NOT NULL,
    justificativa VARCHAR(255),
    registrado_por INT,
    data_registro DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_frequencia_aula
        FOREIGN KEY (id_aula)
        REFERENCES aula(id_aula),

    CONSTRAINT fk_frequencia_matricula
        FOREIGN KEY (id_matricula)
        REFERENCES matricula(id_matricula),

    CONSTRAINT fk_frequencia_usuario
        FOREIGN KEY (registrado_por)
        REFERENCES usuario(id_usuario),

    CONSTRAINT uq_frequencia
        UNIQUE (id_aula, id_matricula)
);

CREATE TABLE avaliacao (
    id_avaliacao INT AUTO_INCREMENT PRIMARY KEY,
    id_turma_professor INT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    tipo VARCHAR(50),
    descricao TEXT,
    data_avaliacao DATE,
    valor_maximo DECIMAL(6,2) DEFAULT 10.00,

    CONSTRAINT fk_avaliacao_turma_professor
        FOREIGN KEY (id_turma_professor)
        REFERENCES turma_professor(id_turma_professor)
);

CREATE TABLE resultado_avaliacao (
    id_resultado INT AUTO_INCREMENT PRIMARY KEY,
    id_avaliacao INT NOT NULL,
    id_matricula INT NOT NULL,
    nota DECIMAL(6,2) NOT NULL,
    observacao TEXT,

    CONSTRAINT fk_resultado_avaliacao
        FOREIGN KEY (id_avaliacao)
        REFERENCES avaliacao(id_avaliacao),

    CONSTRAINT fk_resultado_matricula
        FOREIGN KEY (id_matricula)
        REFERENCES matricula(id_matricula),

    CONSTRAINT uq_resultado
        UNIQUE (id_avaliacao, id_matricula)
);

CREATE TABLE registro_pedagogico (
    id_registro INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    id_aluno INT NOT NULL,
    id_professor INT NOT NULL,
    tipo_registro VARCHAR(50),
    descricao TEXT NOT NULL,
    data_registro DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_registro_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT fk_registro_aluno
        FOREIGN KEY (id_aluno)
        REFERENCES aluno(id_aluno),

    CONSTRAINT fk_registro_professor
        FOREIGN KEY (id_professor)
        REFERENCES professor(id_professor)
);

CREATE TABLE acompanhamento (
    id_acompanhamento INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    id_aluno INT NOT NULL,
    id_responsavel INT,
    criado_por INT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descricao TEXT NOT NULL,
    prioridade VARCHAR(20) DEFAULT 'NORMAL',
    status_acompanhamento VARCHAR(30) DEFAULT 'ABERTO',
    data_inicio DATE NOT NULL,
    data_encerramento DATE,

    CONSTRAINT fk_acomp_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT fk_acomp_aluno
        FOREIGN KEY (id_aluno)
        REFERENCES aluno(id_aluno),

    CONSTRAINT fk_acomp_usuario_responsavel
        FOREIGN KEY (id_responsavel)
        REFERENCES usuario(id_usuario),

    CONSTRAINT fk_acomp_criador
        FOREIGN KEY (criado_por)
        REFERENCES usuario(id_usuario)
);

CREATE TABLE responsavel (
    id_responsavel INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    telefone VARCHAR(20),
    ativo BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_responsavel_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao)
);

CREATE TABLE aluno_responsavel (
    id_aluno_responsavel INT AUTO_INCREMENT PRIMARY KEY,
    id_aluno INT NOT NULL,
    id_responsavel INT NOT NULL,
    parentesco VARCHAR(50),
    recebe_notificacao BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_ar_aluno
        FOREIGN KEY (id_aluno)
        REFERENCES aluno(id_aluno),

    CONSTRAINT fk_ar_responsavel
        FOREIGN KEY (id_responsavel)
        REFERENCES responsavel(id_responsavel),

    CONSTRAINT uq_aluno_responsavel
        UNIQUE (id_aluno, id_responsavel)
);

CREATE TABLE configuracao_frequencia (
    id_configuracao INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    limite_percentual DECIMAL(5,2) NOT NULL DEFAULT 25.00,
    aulas_minimas INT NOT NULL DEFAULT 1,
    considerar_justificadas BOOLEAN DEFAULT TRUE,
    ativa BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_config_frequencia_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT uq_config_instituicao
        UNIQUE (id_instituicao),

    CONSTRAINT chk_limite_frequencia
        CHECK (limite_percentual > 0 AND limite_percentual <= 100),

    CONSTRAINT chk_aulas_minimas
        CHECK (aulas_minimas >= 1)
);

CREATE TABLE regra_alerta_frequencia (
    id_regra INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,

    percentual_faltas DECIMAL(5,2) NOT NULL,
    nivel_alerta VARCHAR(30) NOT NULL,
    prioridade VARCHAR(20) NOT NULL,

    notificar_aluno BOOLEAN NOT NULL DEFAULT 1,
    notificar_responsavel BOOLEAN NOT NULL DEFAULT 0,
    notificar_coordenacao BOOLEAN NOT NULL DEFAULT 0,

    exige_avaliacao_institucional BOOLEAN NOT NULL DEFAULT 0,
    acao_recomendada VARCHAR(500) NOT NULL,

    ativa BOOLEAN NOT NULL DEFAULT 1,

    CONSTRAINT fk_regra_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT uk_regra_percentual
        UNIQUE (id_instituicao, percentual_faltas),

    CONSTRAINT chk_percentual_faltas
        CHECK (percentual_faltas BETWEEN 0 AND 100)
);

CREATE TABLE alerta (
    id_alerta INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    id_aluno INT NOT NULL,
    id_regra INT,
    FOREIGN KEY (id_regra) REFERENCES regra_alerta_frequencia(id_regra),
    id_acompanhamento INT,
    titulo VARCHAR(150) NOT NULL,
    mensagem TEXT NOT NULL,
    tipo_alerta VARCHAR(50) NOT NULL,
    prioridade VARCHAR(20) DEFAULT 'NORMAL',
    status_alerta VARCHAR(30) DEFAULT 'PENDENTE',
    percentual_faltas DECIMAL(5,2),
    limite_aplicado DECIMAL(5,2),
    periodo_inicio DATE,
    periodo_fim DATE,
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    data_resolucao DATETIME,

    CONSTRAINT fk_alerta_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao),

    CONSTRAINT fk_alerta_aluno
        FOREIGN KEY (id_aluno)
        REFERENCES aluno(id_aluno),

    CONSTRAINT fk_alerta_acompanhamento
        FOREIGN KEY (id_acompanhamento)
        REFERENCES acompanhamento(id_acompanhamento)
);

CREATE TABLE alerta_destinatario (
    id_alerta_destinatario INT AUTO_INCREMENT PRIMARY KEY,
    id_alerta INT NOT NULL,
    id_usuario INT,
    id_responsavel INT,
    canal VARCHAR(30) NOT NULL,
    status_envio VARCHAR(30) DEFAULT 'PENDENTE',
    data_envio DATETIME,
    data_visualizacao DATETIME,
    mensagem_erro TEXT,

    CONSTRAINT fk_ad_alerta
        FOREIGN KEY (id_alerta)
        REFERENCES alerta(id_alerta),

    CONSTRAINT fk_ad_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario),

    CONSTRAINT fk_ad_responsavel
        FOREIGN KEY (id_responsavel)
        REFERENCES responsavel(id_responsavel),

    CONSTRAINT chk_alerta_destinatario
        CHECK (
            (id_usuario IS NOT NULL AND id_responsavel IS NULL)
            OR
            (id_usuario IS NULL AND id_responsavel IS NOT NULL)
        )
);

CREATE TABLE integracao (
    id_integracao INT AUTO_INCREMENT PRIMARY KEY,
    id_instituicao INT NOT NULL,
    nome_sistema VARCHAR(150) NOT NULL,
    tipo_integracao VARCHAR(50) NOT NULL,
    endereco_api VARCHAR(255),
    ativa BOOLEAN DEFAULT TRUE,
    data_cadastro DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_integracao_instituicao
        FOREIGN KEY (id_instituicao)
        REFERENCES instituicao(id_instituicao)
);

CREATE TABLE sincronizacao (
    id_sincronizacao INT AUTO_INCREMENT PRIMARY KEY,
    id_integracao INT NOT NULL,
    tipo_operacao VARCHAR(50) NOT NULL,
    status_sincronizacao VARCHAR(30) NOT NULL,
    data_inicio DATETIME DEFAULT CURRENT_TIMESTAMP,
    data_fim DATETIME,
    quantidade_registros INT DEFAULT 0,
    mensagem_erro TEXT,

    CONSTRAINT fk_sincronizacao_integracao
        FOREIGN KEY (id_integracao)
        REFERENCES integracao(id_integracao)
);

-- Necessária para registrar várias intervenções no mesmo acompanhamento.
-- Aplicar uma vez, após aprovação no banco compartilhado.
ALTER TABLE acompanhamento ADD COLUMN historico_intervencoes JSON NULL;

INSERT INTO instituicao
(nome_instituicao, cnpj_instituicao, email_instituicao, telefone_instituicao)
VALUES
('Escola Modelo', '12.345.678/0001-90',
 'contato@escolamodelo.example', '11999999999');
SET @escola = LAST_INSERT_ID();
INSERT INTO perfil (nome_perfil, descricao_perfil)
VALUES
('ADMINISTRADOR', 'Gerenciamento administrativo da plataforma'),
('DIRETOR', 'Acompanhamento geral da instituição'),
('COORDENADOR', 'Gestão pedagógica e acompanhamento escolar'),
('PROFESSOR', 'Acesso às turmas e disciplinas atribuídas'),
('ALUNO', 'Consulta dos próprios dados escolares');
INSERT INTO configuracao_frequencia (id_instituicao,aulas_minimas) VALUES (@escola,10);
INSERT INTO regra_alerta_frequencia
(
    id_instituicao,
    percentual_faltas,
    nivel_alerta,
    prioridade,
    notificar_aluno,
    notificar_responsavel,
    notificar_coordenacao,
    exige_avaliacao_institucional,
    acao_recomendada,
    ativa
)
VALUES
(
    @escola, 5.00, 'ATENCAO', 'BAIXA',
    1, 0, 0, 0,
    'Registrar atenção preventiva e acompanhar a frequência.',
    1
),
(
    @escola, 7.50, 'ALERTA_INICIAL', 'MEDIA',
    1, 1, 1, 1,
    'Comunicar os responsáveis e avaliar as providências institucionais e legais aplicáveis.',
    1
),
(
    @escola, 10.00, 'MODERADO', 'MEDIA',
    1, 1, 1, 0,
    'Iniciar acompanhamento preventivo e investigar os motivos das ausências.',
    1
),
(
    @escola, 15.00, 'ELEVADO', 'ALTA',
    1, 1, 1, 0,
    'Registrar intervenção pedagógica e estabelecer contato com a família.',
    1
),
(
    @escola, 20.00, 'CRITICO', 'ALTA',
    1, 1, 1, 0,
    'Criar plano de intervenção e acompanhar a evolução do estudante.',
    1
),
(
    @escola, 22.50, 'RISCO_MAXIMO', 'CRITICA',
    1, 1, 1, 0,
    'Priorizar o caso e solicitar avaliação imediata da coordenação.',
    1
),
(
    @escola, 25.00, 'LIMITE', 'CRITICA',
    1, 1, 1, 1,
    'Sinalizar risco de reprovação por frequência e encaminhar para análise da instituição.',
    1
);
INSERT INTO responsavel (id_instituicao,nome,email,ativo) VALUES (@escola,'Familiar de exemplo','familia@example.org',1);

SET @escola = (SELECT id_instituicao FROM instituicao WHERE cnpj_instituicao='12.345.678/0001-90');

INSERT INTO professor
(id_instituicao, codigo_externo, nome, email, especialidade, ativo)
VALUES
(@escola, 'PROF001', 'Mariana Costa', 'mariana.costa@escolamodelo.example', 'Matemática', 1),
(@escola, 'PROF002', 'Ricardo Almeida', 'ricardo.almeida@escolamodelo.example', 'Língua Portuguesa', 1),
(@escola, 'PROF003', 'Fernanda Oliveira', 'fernanda.oliveira@escolamodelo.example', 'História', 1);

INSERT INTO aluno
(id_instituicao, codigo_externo, nome, data_nascimento, email, ativo)
VALUES
(@escola, 'ALU001', 'Lucas Mendes', '2010-03-15', 'lucas.mendes@estudantes.example', 1),
(@escola, 'ALU002', 'Ana Clara Souza', '2010-07-22', 'ana.souza@estudantes.example', 1),
(@escola, 'ALU003', 'Pedro Henrique Lima', '2010-01-09', 'pedro.lima@estudantes.example', 1),
(@escola, 'ALU004', 'Beatriz Santos', '2010-11-30', 'beatriz.santos@estudantes.example', 1),
(@escola, 'ALU005', 'Gabriel Ferreira', '2010-05-18', 'gabriel.ferreira@estudantes.example', 1),

(@escola, 'ALU006', 'Mariana Ribeiro', '2009-02-12', 'mariana.ribeiro@estudantes.example', 1),
(@escola, 'ALU007', 'Rafael Carvalho', '2009-08-25', 'rafael.carvalho@estudantes.example', 1),
(@escola, 'ALU008', 'Isabela Martins', '2009-04-03', 'isabela.martins@estudantes.example', 1),
(@escola, 'ALU009', 'Felipe Rodrigues', '2009-09-14', 'felipe.rodrigues@estudantes.example', 1),
(@escola, 'ALU010', 'Camila Gomes', '2009-12-06', 'camila.gomes@estudantes.example', 1),

(@escola, 'ALU011', 'Bruno Nascimento', '2008-06-20', 'bruno.nascimento@estudantes.example', 1),
(@escola, 'ALU012', 'Larissa Araújo', '2008-10-11', 'larissa.araujo@estudantes.example', 1),
(@escola, 'ALU013', 'Matheus Barbosa', '2008-01-27', 'matheus.barbosa@estudantes.example', 1),
(@escola, 'ALU014', 'Sofia Fernandes', '2008-07-08', 'sofia.fernandes@estudantes.example', 1),
(@escola, 'ALU015', 'Gustavo Rocha', '2008-03-19', 'gustavo.rocha@estudantes.example', 1);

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

SELECT
  (SELECT COUNT(*) FROM instituicao) AS escolas,
  (SELECT COUNT(*) FROM perfil) AS perfis,
  (SELECT COUNT(*) FROM aluno) AS alunos_ficticios,
  (SELECT COUNT(*) FROM turma) AS turmas_ficticias;
