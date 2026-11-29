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
public class RegistroPedagogicoService {
    private final ConsultaEscolar consulta;
    private final RegistroPedagogicoRepository repository;
    private final ValidacaoEscolar validacao;

    public List<RegistroPedagogicoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.REGISTRO_PEDAGOGICO, RegistroPedagogico.class, filtros).stream().map(RegistroPedagogicoSaida::de).toList();
    }

    public RegistroPedagogicoSaida buscar(Integer id) {
        return RegistroPedagogicoSaida.de(consulta.exigir(Recurso.REGISTRO_PEDAGOGICO, RegistroPedagogico.class, id));
    }

    @Transactional
    public RegistroPedagogicoSaida criar(RegistroPedagogicoEntrada dados) {
        Sessao.docente();
        validar(dados);
        var registro = new RegistroPedagogico();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    private void validar(RegistroPedagogicoEntrada dados) {
        consulta.exigir(Recurso.ALUNO, Aluno.class, dados.idAluno());
        consulta.exigir(Recurso.PROFESSOR, Professor.class, dados.idProfessor());
        validacao.professorDoAluno(dados.idProfessor(), dados.idAluno());
    }

    private RegistroPedagogicoSaida gravar(RegistroPedagogico registro, RegistroPedagogicoEntrada dados) {
        registro.setIdAluno(dados.idAluno());
        registro.setIdProfessor(dados.idProfessor());
        registro.setTipoRegistro(dados.tipoRegistro());
        registro.setDescricao(dados.descricao());
        repository.saveAndFlush(registro);
        return RegistroPedagogicoSaida.de(registro);
    }
}
