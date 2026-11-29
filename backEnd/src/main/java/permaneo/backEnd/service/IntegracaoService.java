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
public class IntegracaoService {
    private final ConsultaEscolar consulta;
    private final IntegracaoRepository repository;

    public List<IntegracaoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.INTEGRACAO, Integracao.class, filtros).stream().map(IntegracaoSaida::de).toList();
    }

    public IntegracaoSaida buscar(Integer id) {
        return IntegracaoSaida.de(consulta.exigir(Recurso.INTEGRACAO, Integracao.class, id));
    }

    @Transactional
    public IntegracaoSaida criar(IntegracaoEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        var registro = new Integracao();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public IntegracaoSaida atualizar(Integer id, IntegracaoEntrada dados) {
        Sessao.permitir("ADMINISTRADOR", "DIRETOR");
        var registro = consulta.exigir(Recurso.INTEGRACAO, Integracao.class, id);
        return gravar(registro, dados);
    }

    private IntegracaoSaida gravar(Integracao registro, IntegracaoEntrada dados) {
        registro.setNomeSistema(dados.nomeSistema());
        registro.setTipoIntegracao(dados.tipoIntegracao());
        registro.setEnderecoApi(dados.enderecoApi());
        registro.setAtiva(Objects.requireNonNullElse(dados.ativa(), true));
        repository.saveAndFlush(registro);
        return IntegracaoSaida.de(registro);
    }
}
