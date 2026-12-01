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
public class ConfiguracaoFrequenciaService {
    private final ConsultaEscolar consulta;
    private final ConfiguracaoFrequenciaRepository repository;

    public List<ConfiguracaoFrequenciaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.CONFIGURACAO_FREQUENCIA, ConfiguracaoFrequencia.class, filtros).stream().map(ConfiguracaoFrequenciaSaida::de).toList();
    }

    public ConfiguracaoFrequenciaSaida buscar(Integer id) {
        return ConfiguracaoFrequenciaSaida.de(consulta.exigir(Recurso.CONFIGURACAO_FREQUENCIA, ConfiguracaoFrequencia.class, id));
    }

    @Transactional
    public ConfiguracaoFrequenciaSaida criar(ConfiguracaoFrequenciaEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        var registro = new ConfiguracaoFrequencia();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public ConfiguracaoFrequenciaSaida atualizar(Integer id, ConfiguracaoFrequenciaEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        var registro = consulta.exigir(Recurso.CONFIGURACAO_FREQUENCIA, ConfiguracaoFrequencia.class, id);
        return gravar(registro, dados);
    }

    private ConfiguracaoFrequenciaSaida gravar(ConfiguracaoFrequencia registro, ConfiguracaoFrequenciaEntrada dados) {
        registro.setLimitePercentual(Objects.requireNonNullElse(dados.limitePercentual(), new java.math.BigDecimal("25.00")));
        registro.setAulasMinimas(Objects.requireNonNullElse(dados.aulasMinimas(), 1));
        registro.setConsiderarJustificadas(Objects.requireNonNullElse(dados.considerarJustificadas(), true));
        registro.setAtiva(Objects.requireNonNullElse(dados.ativa(), true));
        repository.saveAndFlush(registro);
        return ConfiguracaoFrequenciaSaida.de(registro);
    }
}
