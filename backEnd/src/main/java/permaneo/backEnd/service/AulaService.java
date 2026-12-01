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
public class AulaService {
    private final ConsultaEscolar consulta;
    private final AulaRepository repository;

    public List<AulaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.AULA, Aula.class, filtros).stream().map(AulaSaida::de).toList();
    }

    public AulaSaida buscar(Integer id) {
        return AulaSaida.de(consulta.exigir(Recurso.AULA, Aula.class, id));
    }

    @Transactional
    public AulaSaida criar(AulaEntrada dados) {
        Sessao.docente();
        validar(dados);
        var registro = new Aula();
        return gravar(registro, dados);
    }

    private void validar(AulaEntrada dados) {
        consulta.exigir(Recurso.TURMA_PROFESSOR, TurmaProfessor.class, dados.idTurmaProfessor());
    }

    private AulaSaida gravar(Aula registro, AulaEntrada dados) {
        registro.setIdTurmaProfessor(dados.idTurmaProfessor());
        registro.setDataAula(dados.dataAula());
        registro.setNumeroAula(dados.numeroAula());
        registro.setConteudo(dados.conteudo());
        registro.setObservacao(dados.observacao());
        repository.saveAndFlush(registro);
        return AulaSaida.de(registro);
    }
}
