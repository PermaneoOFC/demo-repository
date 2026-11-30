package permaneo.backEnd.service;

import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import permaneo.backEnd.dto.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.security.Sessao;
import org.springframework.jdbc.core.JdbcTemplate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatriculaService {
    private final ConsultaEscolar consulta;
    private final MatriculaRepository repository;
    private final ValidacaoEscolar validacao;
    private final JdbcTemplate banco;

    public List<MatriculaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.MATRICULA, Matricula.class, filtros).stream().map(MatriculaSaida::de).toList();
    }

    public MatriculaSaida buscar(Integer id) {
        return MatriculaSaida.de(consulta.exigir(Recurso.MATRICULA, Matricula.class, id));
    }

    @Transactional
    public MatriculaSaida criar(MatriculaEntrada dados) {
        Sessao.gestao();
        validar(dados, true);
        var registro = new Matricula();
        return gravar(registro, dados);
    }

    @Transactional
    public MatriculaSaida atualizar(Integer id, MatriculaEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.MATRICULA, Matricula.class, id);
        if (!Objects.equals(registro.getIdAluno(), dados.idAluno()) ||
                !Objects.equals(registro.getIdTurma(), dados.idTurma()))
            throw new IllegalArgumentException("O vínculo do registro é imutável.");
        if (!"ATIVA".equals(registro.getStatusMatricula()) && "ATIVA".equals(dados.statusMatricula()))
            throw ValidacaoEscolar.conflito("Reativação exige nova matrícula.");
        validar(dados, false);
        return gravar(registro, dados);
    }

    @Transactional
    public MatriculaSaida transferir(Integer id, Integer novaTurma) {
        Sessao.gestao();
        var anterior = consulta.exigir(Recurso.MATRICULA, Matricula.class, id);
        if (!"ATIVA".equals(anterior.getStatusMatricula()))
            throw ValidacaoEscolar.conflito("A matrícula de origem precisa estar ativa.");
        if (Objects.equals(anterior.getIdTurma(), novaTurma))
            throw ValidacaoEscolar.conflito("Selecione outra turma.");
        var nova = consulta.exigir(Recurso.TURMA, Turma.class, novaTurma);
        if (!Boolean.TRUE.equals(nova.getAtiva())) throw ValidacaoEscolar.conflito("Turma arquivada.");
        banco.queryForObject("SELECT id_aluno FROM aluno WHERE id_aluno=? AND id_instituicao=? FOR UPDATE", Integer.class,
                anterior.getIdAluno(), Sessao.instituicao());
        anterior.setStatusMatricula("TRANSFERIDA");
        repository.saveAndFlush(anterior);
        return criar(new MatriculaEntrada(anterior.getIdAluno(), novaTurma, java.time.LocalDate.now(), "ATIVA"));
    }

    @Transactional
    public MatriculaSaida inativar(Integer id) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.MATRICULA, Matricula.class, id);
        registro.setStatusMatricula("INATIVA");
        return MatriculaSaida.de(repository.saveAndFlush(registro));
    }

    private void validar(MatriculaEntrada dados, boolean inclusao) {
        consulta.exigir(Recurso.ALUNO, Aluno.class, dados.idAluno());
        var turma = consulta.exigir(Recurso.TURMA, Turma.class, dados.idTurma());
        if (inclusao && "ATIVA".equals(Objects.requireNonNullElse(dados.statusMatricula(), "ATIVA"))) {
            if (!Boolean.TRUE.equals(turma.getAtiva())) throw ValidacaoEscolar.conflito("Turma arquivada.");
            banco.queryForObject("SELECT id_turma FROM turma WHERE id_turma=? FOR UPDATE", Integer.class, dados.idTurma());
            int existentes = banco.queryForObject("SELECT COUNT(*) FROM matricula WHERE id_aluno=? AND status_matricula='ATIVA'", Integer.class, dados.idAluno());
            if (existentes > 0) throw ValidacaoEscolar.conflito("Estudante já possui matrícula ativa.");
            int ocupacao = banco.queryForObject("SELECT COUNT(*) FROM matricula WHERE id_turma=? AND status_matricula='ATIVA'", Integer.class, dados.idTurma());
            if (turma.getCapacidadeMaxima() != null && ocupacao >= turma.getCapacidadeMaxima())
                throw ValidacaoEscolar.conflito("Turma sem vagas disponíveis.");
        }
    }

    private MatriculaSaida gravar(Matricula registro, MatriculaEntrada dados) {
        registro.setIdAluno(dados.idAluno());
        registro.setIdTurma(dados.idTurma());
        registro.setDataMatricula(dados.dataMatricula());
        registro.setStatusMatricula(Objects.requireNonNullElse(dados.statusMatricula(), "ATIVA"));
        repository.saveAndFlush(registro);
        return MatriculaSaida.de(registro);
    }
}
