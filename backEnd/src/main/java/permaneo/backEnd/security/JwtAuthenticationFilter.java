package permaneo.backEnd.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@org.springframework.context.annotation.Profile("!dev | prod | production")
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final Identidades identidades;

    public JwtAuthenticationFilter(JwtService jwtService, Identidades identidades) {
        this.identidades = identidades;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {
            if (jwtService.tokenValido(token)) {

                String email = jwtService.extrairEmail(token);
                String perfil = jwtService.extrairPerfil(token);

                Integer idUsuario =
                        jwtService.extrairIdUsuario(token);

                Integer idInstituicao =
                        jwtService.extrairIdInstituicao(token);

                Integer idPerfil =
                        jwtService.extrairIdPerfil(token);

                if (SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

                    UsuarioAutenticado usuario = identidades.ativa(idUsuario, idInstituicao).orElse(null);
                    if (usuario == null || !usuario.getIdPerfil().equals(idPerfil)
                            || !usuario.getPerfil().equals(perfil) || !usuario.getEmail().equals(email)) {
                        ErroAutenticacao.responder(response,401);
                        return;
                    }

                    var authorities = List.of(
                            new SimpleGrantedAuthority(
                                    "ROLE_" + perfil
                            )
                    );

                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    usuario,
                                    null,
                                    authorities
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
