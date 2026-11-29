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
public class ProfessorService {
    private final ConsultaEscolar consulta;
    private final ProfessorRepository repository;
    private final ValidacaoEscolar validacao;

    public List<ProfessorSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.PROFESSOR, Professor.class, filtros).stream().map(ProfessorSaida::de).toList();
    }

    public ProfessorSaida buscar(Integer id) {
        return ProfessorSaida.de(consulta.exigir(Recurso.PROFESSOR, Professor.class, id));
    }

    @Transactional
    public ProfessorSaida criar(ProfessorEntrada dados) {
        Sessao.gestao();
        validar(dados);
        var registro = new Professor();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public ProfessorSaida atualizar(Integer id, ProfessorEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.PROFESSOR, Professor.class, id);
        validar(dados);
        return gravar(registro, dados);
    }

    private void validar(ProfessorEntrada dados) {
        validacao.usuario(dados.idUsuario(), "PROFESSOR");
    }

    private ProfessorSaida gravar(Professor registro, ProfessorEntrada dados) {
        registro.setIdUsuario(dados.idUsuario());
        registro.setCodigoExterno(dados.codigoExterno());
        registro.setNome(dados.nome());
        registro.setEmail(dados.email());
        registro.setEspecialidade(dados.especialidade());
        registro.setAtivo(Objects.requireNonNullElse(dados.ativo(), true));
        repository.saveAndFlush(registro);
        return ProfessorSaida.de(registro);
    }
}
