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
public class TurmaProfessorService {
    private final ConsultaEscolar consulta;
    private final TurmaProfessorRepository repository;

    public List<TurmaProfessorSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.TURMA_PROFESSOR, TurmaProfessor.class, filtros).stream().map(TurmaProfessorSaida::de).toList();
    }

    public TurmaProfessorSaida buscar(Integer id) {
        return TurmaProfessorSaida.de(consulta.exigir(Recurso.TURMA_PROFESSOR, TurmaProfessor.class, id));
    }

    @Transactional
    public TurmaProfessorSaida criar(TurmaProfessorEntrada dados) {
        Sessao.gestao();
        validar(dados);
        var registro = new TurmaProfessor();
        return gravar(registro, dados);
    }

    private void validar(TurmaProfessorEntrada dados) {
        consulta.exigir(Recurso.PROFESSOR, Professor.class, dados.idProfessor());
        consulta.exigir(Recurso.TURMA, Turma.class, dados.idTurma());
        consulta.exigir(Recurso.DISCIPLINA, Disciplina.class, dados.idDisciplina());
    }

    private TurmaProfessorSaida gravar(TurmaProfessor registro, TurmaProfessorEntrada dados) {
        registro.setIdProfessor(dados.idProfessor());
        registro.setIdTurma(dados.idTurma());
        registro.setIdDisciplina(dados.idDisciplina());
        registro.setDataAtribuicao(dados.dataAtribuicao());
        repository.saveAndFlush(registro);
        return TurmaProfessorSaida.de(registro);
    }
}
