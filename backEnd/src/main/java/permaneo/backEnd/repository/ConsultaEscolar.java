package permaneo.backEnd.repository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import permaneo.backEnd.security.Sessao;
import java.time.LocalDate;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class ConsultaEscolar {
    private final EntityManager em;

    public <T> T exigir(Recurso recurso, Class<T> tipo, Integer id) {
        if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Identificador obrigatório.");
        return listar(recurso, tipo, Map.of(recurso.chave, id.toString())).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado."));
    }

    public <T> List<T> listar(Recurso recurso, Class<T> tipo, Map<String,String> filtros) {
        if (!tipo.equals(recurso.tipo)) throw new IllegalStateException();
        var hql = new StringBuilder("from ").append(tipo.getSimpleName()).append(recurso == Recurso.ALERTA_DESTINATARIO ? " e join fetch e.alerta where " : recurso == Recurso.ALERTA ? " e left join fetch e.regra where " : " e where ")
                .append(recurso.instituicao).append(" = :instituicao");
        var valores = new HashMap<String,Object>();
        valores.put("instituicao", Sessao.instituicao());
        String escopo = switch (Sessao.atual().getPerfil()) {
            case "ADMINISTRADOR", "DIRETOR", "COORDENADOR" -> recurso == Recurso.ALERTA_DESTINATARIO ? "e.idUsuario=:usuario" : "";
            case "PROFESSOR" -> recurso.professor;
            case "ALUNO" -> recurso.aluno;
            default -> null;
        };
        if (escopo == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Consulta não autorizada.");
        if (!escopo.isEmpty()) {
            hql.append(" and ").append(escopo);
            valores.put("usuario", Sessao.usuario());
        }
        int page = inteiro(filtros.getOrDefault("page","0"));
        int size = inteiro(filtros.getOrDefault("size","50"));
        if (page < 0 || size < 1 || size > 200 || (long) page * size > Integer.MAX_VALUE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Paginação inválida. Use size entre 1 e 200.");
        if (filtros.containsKey("inicio") && filtros.containsKey("fim")
                && data(filtros.get("fim")).isBefore(data(filtros.get("inicio"))))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Período invertido.");
        for (var filtro : filtros.entrySet()) {
            String nome = filtro.getKey(), valor = filtro.getValue();
            if (nome.equals("page") || nome.equals("size")) continue;
            if (nome.equals("inicio") || nome.equals("fim")) {
                if (recurso.data == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Período indisponível.");
                LocalDate dia = data(valor);
                boolean hora = Set.of("dataRegistro","dataCriacao","dataInicio").contains(recurso.data)
                        && recurso != Recurso.ACOMPANHAMENTO;
                boolean inicio = nome.equals("inicio");
                hql.append(" and e.").append(recurso.data).append(inicio ? " >= :" : hora ? " < :" : " <= :").append(nome);
                valores.put(nome, hora ? (inicio ? dia : dia.plusDays(1)).atStartOfDay() : dia);
                continue;
            }
            if (nome.equals("naoVisualizadas") && recurso == Recurso.ALERTA_DESTINATARIO) {
                if (booleano(valor)) hql.append(" and e.dataVisualizacao is null");
                continue;
            }
            String relacao = null;
            if ("idTurma".equals(nome) && recurso == Recurso.ALUNO)
                relacao = "exists (select 1 from Matricula m where m.idAluno=e.idAluno and m.idTurma=:vinculoTurma)";
            if ("idTurma".equals(nome) && recurso == Recurso.DISCIPLINA)
                relacao = "exists (select 1 from TurmaProfessor tp where tp.idDisciplina=e.idDisciplina and tp.idTurma=:vinculoTurma)";
            if ("idProfessor".equals(nome) && recurso == Recurso.TURMA)
                relacao = "exists (select 1 from TurmaProfessor tp where tp.idTurma=e.idTurma and tp.idProfessor=:vinculoProfessor)";
            if (relacao != null) {
                int vinculo = inteiro(valor);
                if (nome.equals("idTurma")) exigir(Recurso.TURMA,permaneo.backEnd.model.Turma.class,vinculo);
                else exigir(Recurso.PROFESSOR,permaneo.backEnd.model.Professor.class,vinculo);
                hql.append(" and ").append(relacao);
                valores.put(nome.equals("idTurma") ? "vinculoTurma" : "vinculoProfessor",vinculo);
                continue;
            }
            String campo = recurso.filtros.get(nome);
            if (campo == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Filtro desconhecido.");
            hql.append(" and e.").append(campo).append(" = :").append(nome);
            Object parametro = valor;
            if (nome.startsWith("id") || Set.of("anoLetivo","numeroAula","quantidadeRegistros","aulasMinimas","criadoPor","registradoPor").contains(nome)) parametro = inteiro(valor);
            else if (Set.of("ativo","ativa","recebeNotificacao","considerarJustificadas","notificarAluno","notificarResponsavel","notificarCoordenacao","exigeAvaliacaoInstitucional").contains(nome)) parametro = booleano(valor);
            valores.put(nome, parametro);
        }
        var query = em.createQuery(hql.append(" order by e.").append(recurso.chave).toString(), tipo);
        valores.forEach(query::setParameter);
        return query.setFirstResult(page * size).setMaxResults(size).getResultList();
    }
    private static LocalDate data(String valor) {
        try { return LocalDate.parse(valor); }
        catch (java.time.format.DateTimeParseException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Data inválida."); }
    }
    private static int inteiro(String texto) {
        try { return Integer.parseInt(texto); }
        catch (NumberFormatException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Número inteiro inválido."); }
    }
    private static boolean booleano(String texto) {
        if ("true".equalsIgnoreCase(texto)) return true;
        if ("false".equalsIgnoreCase(texto)) return false;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Valor booleano inválido.");
    }
}
