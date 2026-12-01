package permaneo.backEnd.service;

import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import permaneo.backEnd.security.*;

@Service
@RequiredArgsConstructor
public class ValidacaoEscolar {
    private final Identidades identidades;
    private final JdbcTemplate banco;
    public static ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }
    public void usuario(Integer usuario, String perfil) {
        if (usuario == null) return;
        var identidade = identidades.ativa(usuario, Sessao.instituicao());
        if (identidade.isEmpty() || (perfil == null && "ALUNO".equals(identidade.get().getPerfil())) || (perfil != null && !perfil.equals(identidade.get().getPerfil())))
            throw new IllegalArgumentException("Usuário sem vínculo ativo com o perfil exigido nesta instituição.");
    }
    public void professorDoAluno(int professor, int aluno) {
        int total = banco.queryForObject("""
                SELECT COUNT(*) FROM matricula m JOIN turma_professor tp USING(id_turma)
                WHERE m.id_aluno=? AND tp.id_professor=? AND m.status_matricula='ATIVA'
                """, Integer.class, aluno, professor);
        if (total == 0) throw new IllegalArgumentException("Professor sem atribuição para o estudante.");
    }
    public void integracaoAtiva(int id) {
        if (!Boolean.TRUE.equals(banco.queryForObject("SELECT ativa FROM integracao WHERE id_integracao=? FOR UPDATE", Boolean.class, id)))
            throw conflito("Integração inativa.");
    }
    public void lancamento(int matricula, Integer aula, Integer avaliacao, BigDecimal nota) {
        String origem = aula != null ? "aula" : "avaliacao";
        String valor = aula != null ? "1" : "a.valor_maximo";
        var maximos = banco.queryForList("SELECT " + valor + " FROM " + origem + " a JOIN turma_professor tp USING(id_turma_professor) "
                + "JOIN matricula m USING(id_turma) WHERE a.id_" + origem + "=? AND m.id_matricula=? AND m.status_matricula='ATIVA'",
                BigDecimal.class, aula != null ? aula : avaliacao, matricula);
        if (maximos.isEmpty()) throw new IllegalArgumentException("É necessária matrícula ativa na turma.");
        if (nota != null && (maximos.getFirst() == null || nota.signum() < 0 || nota.compareTo(maximos.getFirst()) > 0))
            throw new IllegalArgumentException("Nota fora do intervalo da avaliação.");
    }
}
