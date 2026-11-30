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
public class DisciplinaService {
    private final ConsultaEscolar consulta;
    private final DisciplinaRepository repository;

    public List<DisciplinaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.DISCIPLINA, Disciplina.class, filtros).stream().map(DisciplinaSaida::de).toList();
    }

    public DisciplinaSaida buscar(Integer id) {
        return DisciplinaSaida.de(consulta.exigir(Recurso.DISCIPLINA, Disciplina.class, id));
    }

    @Transactional
    public DisciplinaSaida criar(DisciplinaEntrada dados) {
        Sessao.gestao();
        var registro = new Disciplina();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public DisciplinaSaida atualizar(Integer id, DisciplinaEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.DISCIPLINA, Disciplina.class, id);
        return gravar(registro, dados);
    }

    @Transactional
    public void excluir(int id) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.DISCIPLINA, Disciplina.class, id);
        repository.delete(registro);
        repository.flush();
    }

    private DisciplinaSaida gravar(Disciplina registro, DisciplinaEntrada dados) {
        registro.setNomeDisciplina(dados.nomeDisciplina());
        registro.setDescricao(dados.descricao());
        repository.saveAndFlush(registro);
        return DisciplinaSaida.de(registro);
    }
}
