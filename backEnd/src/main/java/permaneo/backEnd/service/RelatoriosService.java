package permaneo.backEnd.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class RelatoriosService {
    private final NamedParameterJdbcTemplate banco;
    private final ConsultaEscolar consulta;
    private final Environment ambiente;

    private static final String FREQUENCIA = """
            FROM frequencia f JOIN aula a USING(id_aula) JOIN turma_professor tp USING(id_turma_professor)
            JOIN matricula m ON m.id_matricula=f.id_matricula AND m.id_turma=tp.id_turma
            JOIN aluno al USING(id_aluno) JOIN professor pr USING(id_professor)
            LEFT JOIN configuracao_frequencia cfg ON cfg.id_instituicao=al.id_instituicao AND cfg.ativa
            WHERE al.id_instituicao=:inst AND (:aluno IS NULL OR al.id_aluno=:aluno)
            AND (:turma IS NULL OR m.id_turma=:turma) AND (:disc IS NULL OR tp.id_disciplina=:disc)
            AND (:inicio IS NULL OR a.data_aula>=:inicio) AND (:fim IS NULL OR a.data_aula<=:fim)
            AND (:perfil<>'ALUNO' OR al.id_usuario=:usuario) AND (:perfil<>'PROFESSOR' OR pr.id_usuario=:usuario)
            """;
    private static final String INDICADORES = """
            COUNT(*) aulasRegistradas, COALESCE(SUM(f.status_frequencia='PRESENTE'),0) presencas,
            ROUND(100*AVG(f.status_frequencia='PRESENTE'),2) percentualPresenca,
            ROUND(100*AVG(f.status_frequencia='FALTA' OR (COALESCE(cfg.considerar_justificadas,1)
            AND f.status_frequencia IN ('JUSTIFICADA','FALTA_JUSTIFICADA'))),2) percentualFaltas
            """;
    private MapSqlParameterSource parametros(Integer aluno,Integer turma,Integer disciplina,LocalDate inicio,LocalDate fim) {
        if(inicio!=null && fim!=null && fim.isBefore(inicio)) throw new IllegalArgumentException("Período invertido.");
        return new MapSqlParameterSource().addValue("inst",Sessao.instituicao()).addValue("usuario",Sessao.usuario())
                .addValue("perfil",Sessao.atual().getPerfil()).addValue("aluno",aluno).addValue("turma",turma)
                .addValue("disc",disciplina).addValue("inicio",inicio).addValue("fim",fim);
    }
    public Map<String,Object> frequencia(Integer aluno,Integer turma,Integer disciplina,LocalDate inicio,LocalDate fim) {
        var p=parametros(aluno,turma,disciplina,inicio,fim);
        return banco.queryForMap("SELECT "+INDICADORES+FREQUENCIA,p);
    }
    public List<Map<String,Object>> medias(Integer aluno,Integer turma,Integer disciplina,int page,int size) {
        var p=parametros(aluno,turma,disciplina,null,null).addValue("size",size).addValue("offset",OperacoesService.pular(page,size));
        String criterio=ambiente.getProperty("permaneo.medias."+Sessao.instituicao(),"PONTOS");
        String media=switch(criterio) {
            case "PONTOS" -> "10*SUM(r.nota)/NULLIF(SUM(av.valor_maximo),0)";
            case "AVALIACOES" -> "10*AVG(r.nota/NULLIF(av.valor_maximo,0))";
            default -> throw new IllegalStateException("Critério de média inválido.");
        };
        return banco.queryForList("SELECT m.id_aluno idAluno,m.id_turma idTurma,tp.id_disciplina idDisciplina,COUNT(*) notasLancadas, ROUND("+media+",2) media "+"""
                FROM resultado_avaliacao r JOIN avaliacao av USING(id_avaliacao) JOIN turma_professor tp USING(id_turma_professor)
                JOIN matricula m ON m.id_matricula=r.id_matricula AND m.id_turma=tp.id_turma JOIN aluno al USING(id_aluno)
                JOIN professor pr USING(id_professor) WHERE al.id_instituicao=:inst AND av.valor_maximo>0
                AND (:aluno IS NULL OR al.id_aluno=:aluno) AND (:turma IS NULL OR m.id_turma=:turma)
                AND (:disc IS NULL OR tp.id_disciplina=:disc) AND (:perfil<>'ALUNO' OR al.id_usuario=:usuario)
                AND (:perfil<>'PROFESSOR' OR pr.id_usuario=:usuario)
                GROUP BY m.id_aluno,m.id_turma,tp.id_disciplina ORDER BY m.id_turma,m.id_aluno,tp.id_disciplina LIMIT :size OFFSET :offset
                """,p);
    }

    public Map<String,Object> direcao(LocalDate inicio,LocalDate fim,int page,int size) {
        Sessao.gestao();
        var p=parametros(null,null,null,inicio,fim).addValue("size",size).addValue("offset",OperacoesService.pular(page,size));
        var out=banco.queryForMap("""
                SELECT (SELECT COUNT(*) FROM aluno WHERE id_instituicao=:inst AND ativo) alunos,
                (SELECT COUNT(*) FROM professor WHERE id_instituicao=:inst AND ativo) professores,
                (SELECT COUNT(*) FROM turma WHERE id_instituicao=:inst AND ativa) turmas,
                (SELECT COUNT(*) FROM alerta WHERE id_instituicao=:inst AND status_alerta='PENDENTE') alertasAtivos,
                (SELECT COUNT(*) FROM acompanhamento WHERE id_instituicao=:inst AND status_acompanhamento<>'ENCERRADO') acompanhamentosAbertos,
                (SELECT COUNT(*) FROM acompanhamento WHERE id_instituicao=:inst AND status_acompanhamento='ENCERRADO') acompanhamentosEncerrados
                """,p);
        out.put("frequencia",frequencia(null,null,null,inicio,fim));
        out.put("alertasPorPrioridade", banco.queryForList("SELECT prioridade,COUNT(*) total FROM alerta WHERE id_instituicao=:inst AND status_alerta='PENDENTE' GROUP BY prioridade",p));
        out.put("evolucao",banco.queryForList("SELECT a.data_aula dia,"+INDICADORES+FREQUENCIA+" GROUP BY a.data_aula ORDER BY dia DESC LIMIT :size OFFSET :offset",p));
        out.put("porTurma",banco.queryForList("SELECT m.id_turma idTurma,"+INDICADORES+FREQUENCIA+" GROUP BY m.id_turma ORDER BY m.id_turma LIMIT :size OFFSET :offset",p));
        return out;
    }
    public List<Map<String,Object>> frequenciaDocente(int page,int size) {
        Sessao.permitir("PROFESSOR");
        var p=parametros(null,null,null,null,null).addValue("size",size).addValue("offset",OperacoesService.pular(page,size));
        return banco.queryForList("SELECT m.id_turma idTurma,"+INDICADORES+FREQUENCIA+" GROUP BY m.id_turma ORDER BY m.id_turma LIMIT :size OFFSET :offset",p);
    }
    public List<Map<String,Object>> carometro(int turma,int page,int size) {
        Sessao.docente();
        consulta.exigir(Recurso.TURMA,Turma.class,turma);
        var p=parametros(null,turma,null,null,null).addValue("size",size).addValue("offset",OperacoesService.pular(page,size));
        String acompanhamento = "PROFESSOR".equals(Sessao.atual().getPerfil()) ? "" :
                ", (SELECT COUNT(*) FROM acompanhamento ac WHERE ac.id_aluno=al.id_aluno AND ac.id_instituicao=:inst AND ac.status_acompanhamento<>'ENCERRADO') acompanhamentosAbertos";
        return banco.queryForList("SELECT al.id_aluno idAluno,al.codigo_externo codigoExterno,al.nome,fq.percentualPresenca "+acompanhamento+"""
                 FROM matricula m JOIN aluno al USING(id_aluno)
                 LEFT JOIN (SELECT m.id_matricula,ROUND(100*AVG(f.status_frequencia='PRESENTE'),2) percentualPresenca
                 """+FREQUENCIA+"""
                 GROUP BY m.id_matricula) fq USING(id_matricula)
                 WHERE m.id_turma=:turma AND al.id_instituicao=:inst AND m.status_matricula='ATIVA'
                 ORDER BY al.nome,al.id_aluno LIMIT :size OFFSET :offset
                 """,p);
    }
}
