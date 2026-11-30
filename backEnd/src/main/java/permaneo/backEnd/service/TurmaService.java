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
public class TurmaService {
    private final ConsultaEscolar consulta;
    private final TurmaRepository repository;

    public List<TurmaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.TURMA, Turma.class, filtros).stream().map(TurmaSaida::de).toList();
    }

    public TurmaSaida buscar(Integer id) {
        return TurmaSaida.de(consulta.exigir(Recurso.TURMA, Turma.class, id));
    }

    @Transactional
    public TurmaSaida criar(TurmaEntrada dados) {
        Sessao.gestao();
        var registro = new Turma();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public TurmaSaida atualizar(Integer id, TurmaEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.TURMA, Turma.class, id);
        return gravar(registro, dados);
    }

    @Transactional
    public void excluir(int id) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.TURMA, Turma.class, id);
        registro.setAtiva(false);
        repository.saveAndFlush(registro);
    }

    private TurmaSaida gravar(Turma registro, TurmaEntrada dados) {
        if (dados.idProfessorResponsavel() != null) {
            consulta.exigir(Recurso.PROFESSOR, Professor.class, dados.idProfessorResponsavel());
        }
        registro.setNomeTurma(dados.nomeTurma());
        registro.setAnoLetivo(dados.anoLetivo());
        registro.setTurno(dados.turno());
        registro.setSerie(dados.serie());
        registro.setCapacidadeMaxima(dados.capacidadeMaxima());
        registro.setSala(dados.sala());
        registro.setIdProfessorResponsavel(dados.idProfessorResponsavel());
        registro.setAtiva(Objects.requireNonNullElse(dados.ativa(), true));
        repository.saveAndFlush(registro);
        return TurmaSaida.de(registro);
    }
}
