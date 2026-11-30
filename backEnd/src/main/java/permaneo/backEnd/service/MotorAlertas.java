package permaneo.backEnd.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.*;
import java.util.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
public class MotorAlertas {
    private final JdbcTemplate banco;
    private final ConfiguracaoFrequenciaRepository configuracoes;
    private final RegraAlertaFrequenciaRepository regras;
    private final AlertaRepository alertas;

    private record Periodo(LocalDate inicio, LocalDate fim) {}
    private record Totais(long aulas, long faltas) {}

    public void bloquearMatricula(int matricula) {
        banco.queryForObject("""
                SELECT a.id_aluno FROM aluno a JOIN matricula m USING(id_aluno)
                WHERE m.id_matricula=? AND a.id_instituicao=? FOR UPDATE
                """, Integer.class, matricula, Sessao.instituicao());
    }

    // A transação do lançamento já detém o bloqueio do estudante.
    public void aposFrequencia(int matricula, int aula) {
        int aluno = banco.queryForObject("SELECT id_aluno FROM matricula WHERE id_matricula=?", Integer.class, matricula);
        var dia = banco.queryForObject("SELECT data_aula FROM aula WHERE id_aula=?", LocalDate.class, aula);
        var periodos = new LinkedHashSet<Periodo>();
        periodos.add(new Periodo(dia.withDayOfYear(1), LocalDate.of(dia.getYear(),12,31)));
        periodos.addAll(banco.query("""
                SELECT DISTINCT periodo_inicio, periodo_fim FROM alerta WHERE id_instituicao=? AND id_aluno=?
                AND tipo_alerta='FREQUENCIA' AND ? BETWEEN periodo_inicio AND periodo_fim
                """, (r,i) -> new Periodo(r.getDate(1).toLocalDate(),r.getDate(2).toLocalDate()),
                Sessao.instituicao(), aluno, dia));
        periodos.forEach(p -> calcular(aluno,p));
    }

    @Transactional
    public void reprocessar(int aluno, LocalDate inicio, LocalDate fim) {
        Sessao.gestao();
        if (fim.isBefore(inicio)) throw new IllegalArgumentException("Período invertido.");
        if (banco.queryForList("SELECT id_aluno FROM aluno WHERE id_aluno=? AND id_instituicao=? FOR UPDATE",
                Integer.class, aluno, Sessao.instituicao()).isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Estudante não encontrado.");
        calcular(aluno, new Periodo(inicio,fim));
    }

    private void calcular(int aluno, Periodo p) {
        int instituicao = Sessao.instituicao();
        var config = configuracoes.findByIdInstituicao(instituicao).orElse(null);
        var anteriores = alertas.findByIdInstituicaoAndIdAlunoAndTipoAlertaAndPeriodoInicioAndPeriodoFim(
                instituicao, aluno, "FREQUENCIA", p.inicio(), p.fim());
        RegraAlertaFrequencia regra = null;
        BigDecimal percentual = BigDecimal.ZERO;
        if (config != null && Boolean.TRUE.equals(config.getAtiva())) {
            var totais = banco.queryForObject("""
                    SELECT COUNT(*), COALESCE(SUM(CASE WHEN f.status_frequencia='FALTA'
                      OR (? AND f.status_frequencia IN ('JUSTIFICADA','FALTA_JUSTIFICADA')) THEN 1 ELSE 0 END),0)
                    FROM frequencia f JOIN matricula m USING(id_matricula) JOIN aula a USING(id_aula)
                    WHERE m.id_aluno=? AND a.data_aula BETWEEN ? AND ?
                    """, (r,i) -> new Totais(r.getLong(1),r.getLong(2)), Boolean.TRUE.equals(config.getConsiderarJustificadas()), aluno,p.inicio(),p.fim());
            if (totais.aulas() >= config.getAulasMinimas()) {
                BigDecimal numerador = BigDecimal.valueOf(totais.faltas()).movePointRight(2);
                BigDecimal denominador = BigDecimal.valueOf(totais.aulas());
                percentual = numerador.divide(denominador,2,RoundingMode.HALF_UP);
                regra = regras.findByIdInstituicaoAndAtivaTrueOrderByPercentualFaltasDesc(instituicao).stream()
                        .filter(r -> r.getPercentualFaltas().multiply(denominador).compareTo(numerador) <= 0).findFirst().orElse(null);
            }
        }
        Alerta atual = null;
        for (Alerta anterior : anteriores) {
            if (regra != null && Objects.equals(anterior.getIdRegra(),regra.getIdRegra()) && atual == null) atual = anterior;
            else if ("PENDENTE".equals(anterior.getStatusAlerta())) {
                anterior.setStatusAlerta("SUPERADO");
                anterior.setDataResolucao(LocalDateTime.now());
            }
        }
        if (regra == null) return;
        if (atual != null) {
            atual.setPercentualFaltas(percentual);
            if ("SUPERADO".equals(atual.getStatusAlerta())) {
                atual.setStatusAlerta("PENDENTE");
                atual.setDataResolucao(null);
            }
            return;
        }
        var novo = new Alerta();
        novo.setIdInstituicao(instituicao);
        novo.setIdAluno(aluno);
        novo.setIdRegra(regra.getIdRegra());
        novo.setTitulo("Alerta de frequência - " + regra.getNivelAlerta());
        novo.setMensagem(regra.getAcaoRecomendada());
        novo.setTipoAlerta("FREQUENCIA");
        novo.setPrioridade(regra.getPrioridade());
        novo.setStatusAlerta("PENDENTE");
        novo.setPercentualFaltas(percentual);
        novo.setLimiteAplicado(config.getLimitePercentual());
        novo.setPeriodoInicio(p.inicio());
        novo.setPeriodoFim(p.fim());
        alertas.saveAndFlush(novo);
        notificar(novo, regra);
    }

    private void notificar(Alerta a, RegraAlertaFrequencia regra) {
        int id = a.getIdAlerta();
        if (Boolean.TRUE.equals(regra.getNotificarAluno()))
            banco.update("""
                    INSERT INTO alerta_destinatario(id_alerta,id_usuario,canal)
                    SELECT ?,a.id_usuario,'PORTAL' FROM aluno a JOIN usuario u USING(id_usuario)
                    JOIN usuario_instituicao ui ON ui.id_usuario=u.id_usuario AND ui.id_instituicao=a.id_instituicao
                    JOIN perfil p USING(id_perfil) WHERE a.id_aluno=? AND u.ativo AND p.nome_perfil='ALUNO'
                    """,id,a.getIdAluno());
        if (Boolean.TRUE.equals(regra.getNotificarResponsavel()))
            banco.update("""
                    INSERT INTO alerta_destinatario(id_alerta,id_responsavel,canal)
                    SELECT ?,ar.id_responsavel,'EMAIL' FROM aluno_responsavel ar JOIN responsavel r USING(id_responsavel)
                    WHERE ar.id_aluno=? AND ar.recebe_notificacao AND r.ativo AND r.id_instituicao=?
                    """,id,a.getIdAluno(),a.getIdInstituicao());
        if (Boolean.TRUE.equals(regra.getNotificarCoordenacao()))
            banco.update("""
                    INSERT INTO alerta_destinatario(id_alerta,id_usuario,canal)
                    SELECT ?,ui.id_usuario,'PORTAL' FROM usuario_instituicao ui JOIN perfil p USING(id_perfil)
                    JOIN usuario u USING(id_usuario) WHERE ui.id_instituicao=? AND u.ativo AND p.nome_perfil='COORDENADOR'
                    """,id,a.getIdInstituicao());
    }
}
