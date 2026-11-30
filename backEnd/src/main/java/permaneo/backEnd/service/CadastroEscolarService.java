package permaneo.backEnd.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import permaneo.backEnd.dto.*;
import permaneo.backEnd.model.Turma;
import permaneo.backEnd.repository.ConsultaEscolar;
import permaneo.backEnd.repository.Recurso;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
public class CadastroEscolarService {
    private final AlunoService alunos;
    private final MatriculaService matriculas;
    private final ResponsavelService responsaveis;
    private final AlunoResponsavelService vinculos;
    private final ConsultaEscolar consulta;

    @Transactional
    public MatriculaSaida cadastrar(@Valid CadastroAlunoEntrada dados) {
        Sessao.gestao();
        var turma = consulta.exigir(Recurso.TURMA, Turma.class, dados.idTurma());
        if (!Boolean.TRUE.equals(turma.getAtiva())) throw ValidacaoEscolar.conflito("Turma arquivada.");
        var aluno = alunos.criar(new AlunoEntrada(dados.idUsuario(), dados.numeroMatricula().trim(),
                dados.nome().trim(), dados.dataNascimento(), dados.email(), true, dados.telefone()));
        var matricula = matriculas.criar(new MatriculaEntrada(aluno.idAluno(), dados.idTurma(), dados.dataIngresso(), "ATIVA"));
        var responsavel = responsaveis.criar(new ResponsavelEntrada(dados.nomeResponsavel().trim(), null,
                dados.contatoResponsavel(), true));
        vinculos.criar(new AlunoResponsavelEntrada(aluno.idAluno(), responsavel.idResponsavel(), null, false));
        return matricula;
    }
}
