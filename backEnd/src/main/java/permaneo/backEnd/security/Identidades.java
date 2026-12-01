package permaneo.backEnd.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class Identidades {
    private final JdbcTemplate banco;

    public Optional<UsuarioAutenticado> ativa(int usuario, int instituicao) {
        return banco.query("""
                SELECT u.email_usuario, ui.id_usuario, ui.id_instituicao, p.id_perfil, p.nome_perfil
                FROM usuario_instituicao ui JOIN usuario u USING(id_usuario) JOIN perfil p USING(id_perfil)
                WHERE ui.id_usuario=? AND ui.id_instituicao=? AND u.ativo
                """, (r, i) -> new UsuarioAutenticado(r.getString(1), r.getInt(2),
                r.getInt(3), r.getInt(4), r.getString(5)), usuario, instituicao).stream().findFirst();
    }
}
