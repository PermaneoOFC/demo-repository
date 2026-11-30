-- Execute uma vez, após conferir.sql e backup. Não remove estudantes, turmas ou matrículas.
ALTER TABLE aluno ADD COLUMN telefone VARCHAR(20) NULL,
                  ADD COLUMN foto MEDIUMBLOB NULL,
                  ADD COLUMN foto_tipo VARCHAR(20) NULL;
ALTER TABLE turma ADD COLUMN capacidade_maxima INT NULL,
                  ADD COLUMN sala VARCHAR(50) NULL,
                  ADD COLUMN id_professor_responsavel INT NULL,
                  ADD CONSTRAINT fk_turma_professor_responsavel FOREIGN KEY (id_professor_responsavel) REFERENCES professor(id_professor);
-- Uma transferência pode voltar a uma turma antiga; cada passagem mantém seu próprio histórico.
ALTER TABLE matricula DROP INDEX uq_aluno_turma;
CREATE INDEX ix_matricula_aluno_status ON matricula (id_aluno, status_matricula);
