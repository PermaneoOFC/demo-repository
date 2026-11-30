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
public class RegraAlertaFrequenciaService {
    private final ConsultaEscolar consulta;
    private final RegraAlertaFrequenciaRepository repository;

    public List<RegraAlertaFrequenciaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.REGRA_ALERTA_FREQUENCIA, RegraAlertaFrequencia.class, filtros).stream().map(RegraAlertaFrequenciaSaida::de).toList();
    }

    public RegraAlertaFrequenciaSaida buscar(Integer id) {
        return RegraAlertaFrequenciaSaida.de(consulta.exigir(Recurso.REGRA_ALERTA_FREQUENCIA, RegraAlertaFrequencia.class, id));
    }

    @Transactional
    public RegraAlertaFrequenciaSaida criar(RegraAlertaFrequenciaEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        var registro = new RegraAlertaFrequencia();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public RegraAlertaFrequenciaSaida atualizar(Integer id, RegraAlertaFrequenciaEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        var registro = consulta.exigir(Recurso.REGRA_ALERTA_FREQUENCIA, RegraAlertaFrequencia.class, id);
        return gravar(registro, dados);
    }

    private RegraAlertaFrequenciaSaida gravar(RegraAlertaFrequencia registro, RegraAlertaFrequenciaEntrada dados) {
        registro.setPercentualFaltas(dados.percentualFaltas());
        registro.setNivelAlerta(dados.nivelAlerta());
        registro.setPrioridade(dados.prioridade());
        registro.setNotificarAluno(Objects.requireNonNullElse(dados.notificarAluno(), true));
        registro.setNotificarResponsavel(Objects.requireNonNullElse(dados.notificarResponsavel(), false));
        registro.setNotificarCoordenacao(Objects.requireNonNullElse(dados.notificarCoordenacao(), false));
        registro.setExigeAvaliacaoInstitucional(Objects.requireNonNullElse(dados.exigeAvaliacaoInstitucional(), false));
        registro.setAcaoRecomendada(dados.acaoRecomendada());
        registro.setAtiva(Objects.requireNonNullElse(dados.ativa(), true));
        repository.saveAndFlush(registro);
        return RegraAlertaFrequenciaSaida.de(registro);
    }
}
