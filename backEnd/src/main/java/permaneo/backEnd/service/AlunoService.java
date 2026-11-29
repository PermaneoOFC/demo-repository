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
public class AlunoService {
    private final ConsultaEscolar consulta;
    private final AlunoRepository repository;
    private final ValidacaoEscolar validacao;

    public List<AlunoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.ALUNO, Aluno.class, filtros).stream().map(AlunoSaida::de).toList();
    }

    public AlunoSaida buscar(Integer id) {
        return AlunoSaida.de(consulta.exigir(Recurso.ALUNO, Aluno.class, id));
    }

    @Transactional
    public AlunoSaida criar(AlunoEntrada dados) {
        Sessao.gestao();
        validar(dados);
        var registro = new Aluno();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public AlunoSaida atualizar(Integer id, AlunoEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.ALUNO, Aluno.class, id);
        validar(dados);
        return gravar(registro, dados);
    }

    private void validar(AlunoEntrada dados) {
        validacao.usuario(dados.idUsuario(), "ALUNO");
    }

    private AlunoSaida gravar(Aluno registro, AlunoEntrada dados) {
        registro.setIdUsuario(dados.idUsuario());
        registro.setCodigoExterno(dados.codigoExterno());
        registro.setNome(dados.nome());
        registro.setDataNascimento(dados.dataNascimento());
        registro.setEmail(dados.email());
        registro.setAtivo(Objects.requireNonNullElse(dados.ativo(), true));
        repository.saveAndFlush(registro);
        return AlunoSaida.de(registro);
    }
}
