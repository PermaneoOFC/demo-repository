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
public class ResultadoAvaliacaoService {
    private final ConsultaEscolar consulta;
    private final ResultadoAvaliacaoRepository repository;
    private final ValidacaoEscolar validacao;

    public List<ResultadoAvaliacaoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.RESULTADO_AVALIACAO, ResultadoAvaliacao.class, filtros).stream().map(ResultadoAvaliacaoSaida::de).toList();
    }

    public ResultadoAvaliacaoSaida buscar(Integer id) {
        return ResultadoAvaliacaoSaida.de(consulta.exigir(Recurso.RESULTADO_AVALIACAO, ResultadoAvaliacao.class, id));
    }

    @Transactional
    public ResultadoAvaliacaoSaida criar(ResultadoAvaliacaoEntrada dados) {
        Sessao.docente();
        validar(dados);
        var registro = new ResultadoAvaliacao();
        return gravar(registro, dados);
    }

    @Transactional
    public ResultadoAvaliacaoSaida atualizar(Integer id, ResultadoAvaliacaoEntrada dados) {
        Sessao.docente();
        var registro = consulta.exigir(Recurso.RESULTADO_AVALIACAO, ResultadoAvaliacao.class, id);
        if (!Objects.equals(registro.getIdAvaliacao(), dados.idAvaliacao()) ||
                !Objects.equals(registro.getIdMatricula(), dados.idMatricula()))
            throw new IllegalArgumentException("O vínculo do registro é imutável.");
        validar(dados);
        return gravar(registro, dados);
    }

    private void validar(ResultadoAvaliacaoEntrada dados) {
        consulta.exigir(Recurso.AVALIACAO, Avaliacao.class, dados.idAvaliacao());
        consulta.exigir(Recurso.MATRICULA, Matricula.class, dados.idMatricula());
        validacao.lancamento(dados.idMatricula(), null, dados.idAvaliacao(), dados.nota());
    }

    private ResultadoAvaliacaoSaida gravar(ResultadoAvaliacao registro, ResultadoAvaliacaoEntrada dados) {
        registro.setIdAvaliacao(dados.idAvaliacao());
        registro.setIdMatricula(dados.idMatricula());
        registro.setNota(dados.nota());
        registro.setObservacao(dados.observacao());
        repository.saveAndFlush(registro);
        return ResultadoAvaliacaoSaida.de(registro);
    }

    @Transactional
    public List<ResultadoAvaliacaoSaida> lote(List<ResultadoAvaliacaoEntrada> entradas) {
        if (entradas.isEmpty() || entradas.size() > 200 || entradas.stream().map(ResultadoAvaliacaoEntrada::idAvaliacao).distinct().count() != 1)
            throw new IllegalArgumentException("Informe até 200 registros da mesma avaliação.");
        return entradas.stream().sorted(Comparator.comparing(ResultadoAvaliacaoEntrada::idMatricula)).map(this::criar).toList();
    }
}
