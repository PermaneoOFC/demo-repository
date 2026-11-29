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
public class AlunoResponsavelService {
    private final ConsultaEscolar consulta;
    private final AlunoResponsavelRepository repository;
    private final ValidacaoEscolar validacao;

    public List<AlunoResponsavelSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.ALUNO_RESPONSAVEL, AlunoResponsavel.class, filtros).stream().map(AlunoResponsavelSaida::de).toList();
    }

    public AlunoResponsavelSaida buscar(Integer id) {
        return AlunoResponsavelSaida.de(consulta.exigir(Recurso.ALUNO_RESPONSAVEL, AlunoResponsavel.class, id));
    }

    @Transactional
    public AlunoResponsavelSaida criar(AlunoResponsavelEntrada dados) {
        Sessao.gestao();
        validar(dados);
        var registro = new AlunoResponsavel();
        return gravar(registro, dados);
    }

    @Transactional
    public AlunoResponsavelSaida atualizar(Integer id, AlunoResponsavelEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.ALUNO_RESPONSAVEL, AlunoResponsavel.class, id);
        if (!Objects.equals(registro.getIdAluno(), dados.idAluno()) ||
                !Objects.equals(registro.getIdResponsavel(), dados.idResponsavel()))
            throw new IllegalArgumentException("O vínculo do registro é imutável.");
        validar(dados);
        return gravar(registro, dados);
    }

    private void validar(AlunoResponsavelEntrada dados) {
        consulta.exigir(Recurso.ALUNO, Aluno.class, dados.idAluno());
        consulta.exigir(Recurso.RESPONSAVEL, Responsavel.class, dados.idResponsavel());
    }

    private AlunoResponsavelSaida gravar(AlunoResponsavel registro, AlunoResponsavelEntrada dados) {
        registro.setIdAluno(dados.idAluno());
        registro.setIdResponsavel(dados.idResponsavel());
        registro.setParentesco(dados.parentesco());
        registro.setRecebeNotificacao(Objects.requireNonNullElse(dados.recebeNotificacao(), true));
        repository.saveAndFlush(registro);
        return AlunoResponsavelSaida.de(registro);
    }
}
