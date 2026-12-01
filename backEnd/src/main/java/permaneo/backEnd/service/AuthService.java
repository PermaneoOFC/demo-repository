
package permaneo.backEnd.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import permaneo.backEnd.dto.LoginDTO;
import permaneo.backEnd.dto.LoginRespostaDTO;
import permaneo.backEnd.model.Usuario;
import permaneo.backEnd.model.UsuarioInstituicao;
import permaneo.backEnd.repository.UsuarioRepository;
import permaneo.backEnd.repository.UsuarioInstituicaoRepository;
import permaneo.backEnd.security.JwtService;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioInstituicaoRepository vinculoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            UsuarioInstituicaoRepository vinculoRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.vinculoRepository = vinculoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginRespostaDTO login(LoginDTO dados) {

        Usuario usuario = usuarioRepository
                .findByEmailUsuario(dados.getEmailUsuario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos."
                ));

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário inativo."
            );
        }

        if (!passwordEncoder.matches(
                dados.getSenha(),
                usuario.getSenhaHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos."
            );
        }

        UsuarioInstituicao vinculo = vinculoRepository
                .findByUsuarioIdUsuarioAndInstituicaoIdInstituicao(
                        usuario.getIdUsuario(),
                        dados.getIdInstituicao()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Usuário não possui vínculo com esta instituição."
                ));

        String nomePerfil = vinculo.getPerfil().getNomePerfil();

        String token = jwtService.gerarToken(
                usuario.getEmailUsuario(),
                usuario.getIdUsuario(),
                vinculo.getInstituicao().getIdInstituicao(),
                vinculo.getPerfil().getIdPerfil(),
                nomePerfil
        );

        return new LoginRespostaDTO(
                token,
                "Bearer",
                usuario.getIdUsuario(),
                usuario.getNomeUsuario(),
                usuario.getEmailUsuario(),
                vinculo.getInstituicao().getIdInstituicao(),
                vinculo.getPerfil().getIdPerfil(),
                nomePerfil
        );
    }
}
