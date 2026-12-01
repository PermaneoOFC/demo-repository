package permaneo.backEnd.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import permaneo.backEnd.dto.CadastroUsuarioDTO;
import permaneo.backEnd.dto.UsuarioRespostaDTO;
import permaneo.backEnd.model.Usuario;
import permaneo.backEnd.model.UsuarioInstituicao;
import permaneo.backEnd.model.Instituicao;
import permaneo.backEnd.model.Perfil;
import permaneo.backEnd.repository.UsuarioRepository;
import permaneo.backEnd.repository.UsuarioInstituicaoRepository;
import permaneo.backEnd.repository.InstituicaoRepository;
import permaneo.backEnd.repository.PerfilRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioInstituicaoRepository vinculoRepository;
    private final InstituicaoRepository instituicaoRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            UsuarioInstituicaoRepository vinculoRepository,
            InstituicaoRepository instituicaoRepository,
            PerfilRepository perfilRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.vinculoRepository = vinculoRepository;
        this.instituicaoRepository = instituicaoRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioRespostaDTO cadastrar(CadastroUsuarioDTO dados) {

        if (dados.getSenha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("A senha excede o limite de 72 bytes.");
        if (dados.getIdInstituicao() != permaneo.backEnd.security.Sessao.instituicao())
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Instituição não autorizada.");
        if (usuarioRepository.existsByEmailUsuario(dados.getEmailUsuario())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        Instituicao instituicao = instituicaoRepository
                .findById(dados.getIdInstituicao())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Instituição não encontrada."));

        Perfil perfil = perfilRepository
                .findById(dados.getIdPerfil())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Perfil não encontrado."));

        Usuario usuario = new Usuario();

        usuario.setNomeUsuario(dados.getNomeUsuario());
        usuario.setEmailUsuario(dados.getEmailUsuario());
        usuario.setSenhaHash(passwordEncoder.encode(dados.getSenha()));
        usuario.setAtivo(true);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        UsuarioInstituicao vinculo = new UsuarioInstituicao();

        vinculo.setUsuario(usuarioSalvo);
        vinculo.setInstituicao(instituicao);
        vinculo.setPerfil(perfil);

        vinculoRepository.save(vinculo);

        return new UsuarioRespostaDTO(
                usuarioSalvo.getIdUsuario(),
                usuarioSalvo.getNomeUsuario(),
                usuarioSalvo.getEmailUsuario(),
                usuarioSalvo.getAtivo(),
                instituicao.getIdInstituicao(),
                perfil.getIdPerfil()
        );
    }
}
