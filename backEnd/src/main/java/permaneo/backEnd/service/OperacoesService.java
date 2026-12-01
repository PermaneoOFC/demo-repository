package permaneo.backEnd.service;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import permaneo.backEnd.dto.Operacoes.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional
public class OperacoesService {
    private final JdbcTemplate banco;
    private final ConsultaEscolar consulta;
    private final ValidacaoEscolar validacao;

    private void alterado(int linhas) {
        if (linhas == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro ou estado incompatível.");
    }
    public void visualizar(int id) {
        consulta.exigir(Recurso.ALERTA_DESTINATARIO, AlertaDestinatario.class,id);
        banco.update("UPDATE alerta_destinatario SET data_visualizacao=COALESCE(data_visualizacao,NOW()) WHERE id_alerta_destinatario=? AND id_usuario=?", id,Sessao.usuario());
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> fila(String status,int page,int size) {
        Sessao.permitir("ADMINISTRADOR","DIRETOR");
        if (!Set.of("PENDENTE","FALHA","ENVIADO").contains(status)) throw new IllegalArgumentException("Status de envio inválido.");
        return banco.queryForList("""
                SELECT d.id_alerta_destinatario idAlertaDestinatario,d.id_alerta idAlerta,d.id_usuario idUsuario,
                  d.id_responsavel idResponsavel,d.canal,d.status_envio statusEnvio,d.mensagem_erro mensagemErro,
                  COALESCE(r.email,u.email_usuario) email,a.titulo,a.mensagem
                FROM alerta_destinatario d JOIN alerta a USING(id_alerta)
                LEFT JOIN responsavel r ON r.id_responsavel=d.id_responsavel AND r.id_instituicao=a.id_instituicao
                LEFT JOIN usuario u USING(id_usuario)
                WHERE a.id_instituicao=? AND d.status_envio=? AND (r.id_responsavel IS NULL OR EXISTS (
                  SELECT 1 FROM aluno_responsavel ar WHERE ar.id_responsavel=r.id_responsavel
                  AND ar.id_aluno=a.id_aluno AND ar.recebe_notificacao AND r.ativo))
                ORDER BY d.id_alerta_destinatario LIMIT ? OFFSET ?
                """,Sessao.instituicao(),status,size,pular(page,size));
    }

    public void entrega(int id, Entrega dados) {
        Sessao.permitir("ADMINISTRADOR","DIRETOR");
        if (!dados.sucesso() && (dados.mensagemErro()==null || dados.mensagemErro().isBlank()))
            throw new IllegalArgumentException("Informe o motivo da falha.");
        alterado(banco.update("""
                UPDATE alerta_destinatario d JOIN alerta a USING(id_alerta)
                SET d.status_envio=?,d.data_envio=IF(?,NOW(),NULL),d.mensagem_erro=?
                WHERE d.id_alerta_destinatario=? AND a.id_instituicao=? AND d.status_envio IN ('PENDENTE','FALHA')
                """, dados.sucesso()?"ENVIADO":"FALHA",dados.sucesso(),dados.sucesso()?null:dados.mensagemErro(),id,Sessao.instituicao()));
    }
    public void finalizar(int id, Finalizacao dados) {
        Sessao.permitir("ADMINISTRADOR","DIRETOR");
        alterado(banco.update("""
                UPDATE sincronizacao s JOIN integracao i USING(id_integracao)
                SET s.status_sincronizacao=?,s.data_fim=NOW(),s.quantidade_registros=?,s.mensagem_erro=?
                WHERE s.id_sincronizacao=? AND i.id_instituicao=? AND s.status_sincronizacao='EM_ANDAMENTO'
                """,dados.mensagemErro()==null?"CONCLUIDA":"FALHA",dados.quantidadeRegistros(),dados.mensagemErro(),id,Sessao.instituicao()));
    }
    public void vincularAlerta(int id, int acompanhamento) {
        Sessao.gestao();
        var a=consulta.exigir(Recurso.ALERTA,Alerta.class,id);
        var ac=consulta.exigir(Recurso.ACOMPANHAMENTO,Acompanhamento.class,acompanhamento);
        if (!a.getIdAluno().equals(ac.getIdAluno())) throw new IllegalArgumentException("Estudantes diferentes.");
        alterado(banco.update("UPDATE alerta SET id_acompanhamento=? WHERE id_alerta=? AND (id_acompanhamento IS NULL OR id_acompanhamento=?)",acompanhamento,id,acompanhamento));
    }
    public void resolver(int id) {
        Sessao.gestao();
        alterado(banco.update("UPDATE alerta SET status_alerta='RESOLVIDO', data_resolucao=COALESCE(data_resolucao,NOW()) WHERE id_alerta=? AND id_instituicao=? AND status_alerta IN ('PENDENTE','RESOLVIDO')", id,Sessao.instituicao()));
    }
    public void andamento(int id, Andamento dados) {
        Sessao.gestao();
        if (dados.status()==null && dados.prioridade()==null && dados.idResponsavel()==null)
            throw new IllegalArgumentException("Informe status, prioridade ou responsável.");
        validacao.usuario(dados.idResponsavel(),null);
        alterado(banco.update("""
                UPDATE acompanhamento SET prioridade=COALESCE(?,prioridade),id_responsavel=COALESCE(?,id_responsavel),
                status_acompanhamento=COALESCE(?,status_acompanhamento),data_encerramento=IF(?='ENCERRADO',CURRENT_DATE,data_encerramento)
                WHERE id_acompanhamento=? AND id_instituicao=? AND status_acompanhamento<>'ENCERRADO'
                """,dados.prioridade(),dados.idResponsavel(),dados.status(),dados.status(),id,Sessao.instituicao()));
        evento(id,"Atualização",dados.status(),dados.prioridade(),dados.idResponsavel());
    }
    public void intervir(int id, String texto) {
        Sessao.gestao();
        var estados=banco.queryForList("SELECT status_acompanhamento FROM acompanhamento WHERE id_acompanhamento=? AND id_instituicao=? FOR UPDATE",String.class,id,Sessao.instituicao());
        if (estados.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Acompanhamento não encontrado.");
        if ("ENCERRADO".equals(estados.getFirst())) throw ValidacaoEscolar.conflito("Acompanhamento encerrado.");
        evento(id,texto,null,null,null);
    }
    public void evento(int id,String texto,String status,String prioridade,Integer responsavel) {
        alterado(banco.update("""
                UPDATE acompanhamento SET historico_intervencoes=JSON_ARRAY_APPEND(COALESCE(historico_intervencoes,JSON_ARRAY()), '$',
                  JSON_OBJECT('data',NOW(6),'idUsuario',?,'descricao',?,'status',?,'prioridade',?,'idResponsavel',?))
                WHERE id_acompanhamento=? AND id_instituicao=?
                """,Sessao.usuario(),texto,status,prioridade,responsavel,id,Sessao.instituicao()));
    }
    public List<Map<String,Object>> historico(int id,int page,int size) {
        Sessao.gestao();
        consulta.exigir(Recurso.ACOMPANHAMENTO,Acompanhamento.class,id);
        return banco.queryForList("""
                SELECT h.* FROM acompanhamento ac JOIN JSON_TABLE(ac.historico_intervencoes,'$[*]'
                  COLUMNS(ordem FOR ORDINALITY, data VARCHAR(32) PATH '$.data',idUsuario INT PATH '$.idUsuario',
                  descricao VARCHAR(4000) PATH '$.descricao',status VARCHAR(30) PATH '$.status',
                  prioridade VARCHAR(20) PATH '$.prioridade',idResponsavel INT PATH '$.idResponsavel')) h ON TRUE
                WHERE ac.id_acompanhamento=? AND ac.id_instituicao=? ORDER BY h.ordem LIMIT ? OFFSET ?
                """,id,Sessao.instituicao(),size,pular(page,size));
    }
    public static int pular(int page,int size) {
        if (size<1 || size>200 || page<0 || (long)size*page>Integer.MAX_VALUE) throw new IllegalArgumentException("Paginação inválida.");
        return page*size;
    }
}
