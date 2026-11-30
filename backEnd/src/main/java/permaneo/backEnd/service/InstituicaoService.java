package permaneo.backEnd.service;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import permaneo.backEnd.model.Instituicao;
import permaneo.backEnd.dto.Operacoes.InstituicaoEntrada;
import permaneo.backEnd.repository.InstituicaoRepository;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional
public class InstituicaoService {
    private final InstituicaoRepository repository;
    private final JdbcTemplate banco;
    public List<Instituicao> listarTodas() { return repository.findAllById(List.of(Sessao.instituicao())); }
    public Optional<Instituicao> buscarPorId(Integer id) { return id==Sessao.instituicao()?repository.findById(id):Optional.empty(); }
    public Instituicao salvar(Integer id, InstituicaoEntrada dados) {
        var entidade = id==null ? new Instituicao() : buscarPorId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Instituição não encontrada."));
        entidade.setNomeInstituicao(dados.nomeInstituicao());
        entidade.setEmailInstituicao(dados.emailInstituicao());
        entidade.setCnpjInstituicao(dados.cnpjInstituicao());
        entidade.setTelefoneInstituicao(dados.telefoneInstituicao());
        repository.saveAndFlush(entidade);
        if (id==null) banco.update("INSERT INTO usuario_instituicao(id_usuario,id_instituicao,id_perfil) VALUES(?,?,?)",Sessao.usuario(),entidade.getIdInstituicao(),Sessao.atual().getIdPerfil());
        return entidade;
    }
    public void excluir(Integer id) {
        if (buscarPorId(id).isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Instituição não encontrada.");
        banco.update("DELETE FROM usuario_instituicao WHERE id_instituicao=? AND id_usuario=?",id,Sessao.usuario());
        repository.deleteById(id);
        repository.flush();
    }
}
