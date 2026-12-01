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
public class AvaliacaoService {
    private final ConsultaEscolar consulta;
    private final AvaliacaoRepository repository;

    public List<AvaliacaoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.AVALIACAO, Avaliacao.class, filtros).stream().map(AvaliacaoSaida::de).toList();
    }

    public AvaliacaoSaida buscar(Integer id) {
        return AvaliacaoSaida.de(consulta.exigir(Recurso.AVALIACAO, Avaliacao.class, id));
    }

    @Transactional
    public AvaliacaoSaida criar(AvaliacaoEntrada dados) {
        Sessao.docente();
        validar(dados);
        var registro = new Avaliacao();
        return gravar(registro, dados);
    }

    private void validar(AvaliacaoEntrada dados) {
        consulta.exigir(Recurso.TURMA_PROFESSOR, TurmaProfessor.class, dados.idTurmaProfessor());
    }

    private AvaliacaoSaida gravar(Avaliacao registro, AvaliacaoEntrada dados) {
        registro.setIdTurmaProfessor(dados.idTurmaProfessor());
        registro.setTitulo(dados.titulo());
        registro.setTipo(dados.tipo());
        registro.setDescricao(dados.descricao());
        registro.setDataAvaliacao(dados.dataAvaliacao());
        registro.setValorMaximo(Objects.requireNonNullElse(dados.valorMaximo(), new java.math.BigDecimal("10.00")));
        repository.saveAndFlush(registro);
        return AvaliacaoSaida.de(registro);
    }
}
