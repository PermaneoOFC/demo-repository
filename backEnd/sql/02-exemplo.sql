INSERT INTO instituicao
(nome_instituicao, cnpj_instituicao, email_instituicao, telefone_instituicao)
VALUES
('Escola Modelo', '12.345.678/0001-90',
 'contato@escolamodelo.com', '11999999999');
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
