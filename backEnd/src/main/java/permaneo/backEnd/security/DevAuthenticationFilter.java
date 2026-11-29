package permaneo.backEnd.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
@Profile("dev & !prod & !production")
public class DevAuthenticationFilter extends OncePerRequestFilter {
    private final Identidades identidades;
    private final int usuario;
    private final int instituicao;

    public DevAuthenticationFilter(Identidades identidades, @Value("${DEV_USER_ID}") int usuario,
                                   @Value("${DEV_INSTITUTION_ID}") int instituicao) {
        this.identidades = identidades;
        this.usuario = usuario;
        this.instituicao = instituicao;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        identidades.ativa(usuario, instituicao).ifPresent(p ->
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                        p, null, List.of(new SimpleGrantedAuthority("ROLE_" + p.getPerfil())))));
        chain.doFilter(request, response);
    }
}
