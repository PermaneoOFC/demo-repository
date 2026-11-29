package permaneo.backEnd.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;

public final class Sessao {
    private Sessao() {}
    public static UsuarioAutenticado atual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioAutenticado usuario))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
        return usuario;
    }
    public static int instituicao() { return atual().getIdInstituicao(); }
    public static int usuario() { return atual().getIdUsuario(); }
    public static void permitir(String... perfis) {
        if (!Set.of(perfis).contains(atual().getPerfil()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Operação indisponível para este perfil.");
    }
    public static void gestao() { permitir("ADMINISTRADOR", "DIRETOR", "COORDENADOR"); }
    public static void docente() { permitir("ADMINISTRADOR", "DIRETOR", "COORDENADOR", "PROFESSOR"); }
}
