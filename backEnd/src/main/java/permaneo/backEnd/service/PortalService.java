package permaneo.backEnd.service;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class PortalService {
    private final RelatoriosService relatorios;
    private final TurmaProfessorService turmaProfessor;
    private final TurmaService turma;
    private final DisciplinaService disciplina;
    private final MatriculaService matricula;
    private final AulaService aula;
    private final AvaliacaoService avaliacao;
    private final ResultadoAvaliacaoService resultadoAvaliacao;
    private final RegistroPedagogicoService registroPedagogico;
    private final AlunoService aluno;
    private final FrequenciaService frequencia;
    private final AlertaDestinatarioService alertaDestinatario;

    public Map<String,Object> professor(int page,int size) {
        Sessao.permitir("PROFESSOR");
        var pag = Map.of("page",Integer.toString(page),"size",Integer.toString(size));
        var resposta = new LinkedHashMap<String,Object>();
        resposta.put("frequenciaPorTurma",relatorios.frequenciaDocente(page,size));
        resposta.put("atribuicoes",turmaProfessor.listar(pag));
        resposta.put("turmas",turma.listar(pag));
        resposta.put("disciplinas",disciplina.listar(pag));
        resposta.put("matriculas",matricula.listar(pag));
        resposta.put("aulas",aula.listar(pag));
        resposta.put("avaliacoes",avaliacao.listar(pag));
        resposta.put("resultados",resultadoAvaliacao.listar(pag));
        resposta.put("registros-pedagogicos",registroPedagogico.listar(pag));
        resposta.put("frequenciaResumo",relatorios.frequencia(null,null,null,null,null));
        resposta.put("medias",relatorios.medias(null,null,null,page,size));
        return resposta;
    }

    public Map<String,Object> estudante(int page,int size) {
        Sessao.permitir("ALUNO");
        var pag = Map.of("page",Integer.toString(page),"size",Integer.toString(size));
        var resposta = new LinkedHashMap<String,Object>();
        resposta.put("alunos",aluno.listar(Map.of()));
        resposta.put("disciplinas",disciplina.listar(pag));
        resposta.put("avaliacoes",avaliacao.listar(pag));
        resposta.put("resultados",resultadoAvaliacao.listar(pag));
        resposta.put("frequencias",frequencia.listar(pag));
        resposta.put("notificacoes",alertaDestinatario.listar(pag));
        resposta.put("frequenciaResumo",relatorios.frequencia(null,null,null,null,null));
        resposta.put("medias",relatorios.medias(null,null,null,page,size));
        return resposta;
    }
}
