package permaneo.backEnd.service;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import permaneo.backEnd.dto.Operacoes.*;
import permaneo.backEnd.repository.PerfilRepository;
import permaneo.backEnd.model.Perfil;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional
public class GestaoUsuarios {
    private final JdbcTemplate banco;
    private final PerfilRepository perfis;
    public List<Perfil> perfis() { return perfis.findAll(); }
    public List<Map<String,Object>> usuarios(Integer id,int page,int size) {
        return banco.queryForList("""
                SELECT u.id_usuario idUsuario,u.nome_usuario nomeUsuario,u.email_usuario emailUsuario,u.ativo,
                  ui.id_instituicao idInstituicao, ui.id_perfil idPerfil, p.nome_perfil perfil
                FROM usuario_instituicao ui JOIN usuario u USING(id_usuario) JOIN perfil p USING(id_perfil)
                WHERE ui.id_instituicao=? AND (? IS NULL OR u.id_usuario=?) ORDER BY u.id_usuario LIMIT ? OFFSET ?
                """,Sessao.instituicao(),id,id,size,OperacoesService.pular(page,size));
    }
    public Map<String,Object> usuario(int id) {
        return usuarios(id,0,1).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Usuário não encontrado."));
    }
    public void vincular(Vinculo dados) {
        int conhecido=banco.queryForObject("""
                SELECT COUNT(*) FROM usuario_instituicao origem JOIN usuario_instituicao gestor USING(id_instituicao)
                JOIN perfil p ON p.id_perfil=gestor.id_perfil WHERE origem.id_usuario=? AND gestor.id_usuario=? AND p.nome_perfil='ADMINISTRADOR'
                """,Integer.class,dados.idUsuario(),Sessao.usuario());
        if (conhecido==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Usuário fora da gestão do administrador.");
        if (!perfis.existsById(dados.idPerfil())) throw new IllegalArgumentException("Perfil inválido.");
        banco.update("INSERT INTO usuario_instituicao(id_usuario,id_instituicao,id_perfil) VALUES(?,?,?)",dados.idUsuario(),Sessao.instituicao(),dados.idPerfil());
    }
    public void perfil(int id,int perfil) {
        usuario(id);
        if (id==Sessao.usuario()) throw ValidacaoEscolar.conflito("Use outro administrador para alterar seu perfil.");
        if (!perfis.existsById(perfil)) throw new IllegalArgumentException("Perfil inválido.");
        banco.update("UPDATE usuario_instituicao SET id_perfil=? WHERE id_usuario=? AND id_instituicao=?",perfil,id,Sessao.instituicao());
    }
    public void atualizar(int id, Conta conta) {
        usuario(id);
        int linhas=banco.update("""
                UPDATE usuario u SET nome_usuario=?,email_usuario=? WHERE id_usuario=? AND NOT EXISTS
                (SELECT 1 FROM usuario_instituicao ui WHERE ui.id_usuario=u.id_usuario AND ui.id_instituicao<>?)
                """,conta.nomeUsuario(),conta.emailUsuario(),id,Sessao.instituicao());
        if (linhas==0) throw ValidacaoEscolar.conflito("Conta compartilhada entre instituições.");
    }
    public void ativacao(int id,boolean ativo) {
        usuario(id);
        if (id==Sessao.usuario()) throw ValidacaoEscolar.conflito("Use outro administrador para alterar sua conta.");
        int alterados=banco.update("""
                UPDATE usuario u SET u.ativo=? WHERE u.id_usuario=? AND NOT EXISTS (
                    SELECT 1 FROM usuario_instituicao ui WHERE ui.id_usuario=u.id_usuario AND ui.id_instituicao<>?)
                """,ativo,id,Sessao.instituicao());
        if(alterados==0) throw ValidacaoEscolar.conflito("Conta compartilhada entre instituições.");
    }
}
