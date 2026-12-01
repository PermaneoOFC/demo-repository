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
public class ResponsavelService {
    private final ConsultaEscolar consulta;
    private final ResponsavelRepository repository;

    public List<ResponsavelSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.RESPONSAVEL, Responsavel.class, filtros).stream().map(ResponsavelSaida::de).toList();
    }

    public ResponsavelSaida buscar(Integer id) {
        return ResponsavelSaida.de(consulta.exigir(Recurso.RESPONSAVEL, Responsavel.class, id));
    }

    @Transactional
    public ResponsavelSaida criar(ResponsavelEntrada dados) {
        Sessao.gestao();
        var registro = new Responsavel();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public ResponsavelSaida atualizar(Integer id, ResponsavelEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.RESPONSAVEL, Responsavel.class, id);
        return gravar(registro, dados);
    }

    private ResponsavelSaida gravar(Responsavel registro, ResponsavelEntrada dados) {
        registro.setNome(dados.nome());
        registro.setEmail(dados.email());
        registro.setTelefone(dados.telefone());
        registro.setAtivo(Objects.requireNonNullElse(dados.ativo(), true));
        repository.saveAndFlush(registro);
        return ResponsavelSaida.de(registro);
    }
}
