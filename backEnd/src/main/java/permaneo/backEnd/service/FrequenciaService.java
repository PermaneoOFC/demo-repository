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
public class FrequenciaService {
    private final ConsultaEscolar consulta;
    private final FrequenciaRepository repository;
    private final ValidacaoEscolar validacao;
    private final MotorAlertas motor;

    public List<FrequenciaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.FREQUENCIA, Frequencia.class, filtros).stream().map(FrequenciaSaida::de).toList();
    }

    public FrequenciaSaida buscar(Integer id) {
        return FrequenciaSaida.de(consulta.exigir(Recurso.FREQUENCIA, Frequencia.class, id));
    }

    @Transactional
    public FrequenciaSaida criar(FrequenciaEntrada dados) {
        Sessao.docente();
        validar(dados);
        var registro = new Frequencia();
        motor.bloquearMatricula(dados.idMatricula());
        if (repository.existsByIdAulaAndIdMatricula(dados.idAula(), dados.idMatricula()))
            throw ValidacaoEscolar.conflito("Já existe frequência para esta aula e matrícula.");
        registro.setRegistradoPor(Sessao.usuario());
        return gravar(registro, dados);
    }

    @Transactional
    public FrequenciaSaida atualizar(Integer id, FrequenciaEntrada dados) {
        Sessao.docente();
        var registro = consulta.exigir(Recurso.FREQUENCIA, Frequencia.class, id);
        if (!Objects.equals(registro.getIdAula(), dados.idAula()) ||
                !Objects.equals(registro.getIdMatricula(), dados.idMatricula()))
            throw new IllegalArgumentException("O vínculo do registro é imutável.");
        validar(dados);
        motor.bloquearMatricula(dados.idMatricula());
        registro.setRegistradoPor(Sessao.usuario());
        return gravar(registro, dados);
    }

    private void validar(FrequenciaEntrada dados) {
        consulta.exigir(Recurso.AULA, Aula.class, dados.idAula());
        consulta.exigir(Recurso.MATRICULA, Matricula.class, dados.idMatricula());
        validacao.lancamento(dados.idMatricula(), dados.idAula(), null, null);
    }

    private FrequenciaSaida gravar(Frequencia registro, FrequenciaEntrada dados) {
        registro.setIdAula(dados.idAula());
        registro.setIdMatricula(dados.idMatricula());
        registro.setStatusFrequencia(dados.statusFrequencia());
        registro.setJustificativa(dados.justificativa());
        repository.saveAndFlush(registro);
        motor.aposFrequencia(registro.getIdMatricula(), registro.getIdAula());
        return FrequenciaSaida.de(registro);
    }

    @Transactional
    public List<FrequenciaSaida> lote(List<FrequenciaEntrada> entradas) {
        if (entradas.isEmpty() || entradas.size() > 200 || entradas.stream().map(FrequenciaEntrada::idAula).distinct().count() != 1)
            throw new IllegalArgumentException("Informe até 200 registros da mesma aula.");
        return entradas.stream().sorted(Comparator.comparing(FrequenciaEntrada::idMatricula)).map(this::criar).toList();
    }
}
