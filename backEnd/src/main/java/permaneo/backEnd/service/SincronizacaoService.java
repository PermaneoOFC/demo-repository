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
public class SincronizacaoService {
    private final ConsultaEscolar consulta;
    private final SincronizacaoRepository repository;
    private final ValidacaoEscolar validacao;

    public List<SincronizacaoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.SINCRONIZACAO, Sincronizacao.class, filtros).stream().map(SincronizacaoSaida::de).toList();
    }

    public SincronizacaoSaida buscar(Integer id) {
        return SincronizacaoSaida.de(consulta.exigir(Recurso.SINCRONIZACAO, Sincronizacao.class, id));
    }

    @Transactional
    public SincronizacaoSaida criar(SincronizacaoEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        validar(dados);
        var registro = new Sincronizacao();
        registro.setStatusSincronizacao("EM_ANDAMENTO");
        return gravar(registro, dados);
    }

    private void validar(SincronizacaoEntrada dados) {
        consulta.exigir(Recurso.INTEGRACAO, Integracao.class, dados.idIntegracao());
        validacao.integracaoAtiva(dados.idIntegracao());
    }

    private SincronizacaoSaida gravar(Sincronizacao registro, SincronizacaoEntrada dados) {
        registro.setIdIntegracao(dados.idIntegracao());
        registro.setTipoOperacao(dados.tipoOperacao());
        repository.saveAndFlush(registro);
        return SincronizacaoSaida.de(registro);
    }
}
