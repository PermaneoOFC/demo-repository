package permaneo.backEnd.service;

import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import permaneo.backEnd.dto.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatriculaService {
    private final ConsultaEscolar consulta;
    private final MatriculaRepository repository;
    private final ValidacaoEscolar validacao;

    public List<MatriculaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.MATRICULA, Matricula.class, filtros).stream().map(MatriculaSaida::de).toList();
    }

    public MatriculaSaida buscar(Integer id) {
        return MatriculaSaida.de(consulta.exigir(Recurso.MATRICULA, Matricula.class, id));
    }

    @Transactional
    public MatriculaSaida criar(MatriculaEntrada dados) {
        Sessao.gestao();
        validar(dados);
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
        validar(dados);
        return gravar(registro, dados);
    }

    private void validar(MatriculaEntrada dados) {
        consulta.exigir(Recurso.ALUNO, Aluno.class, dados.idAluno());
        consulta.exigir(Recurso.TURMA, Turma.class, dados.idTurma());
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
