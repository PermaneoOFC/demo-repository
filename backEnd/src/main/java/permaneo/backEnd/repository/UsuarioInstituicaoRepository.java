
package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.UsuarioInstituicao;

import java.util.List;
import java.util.Optional;

public interface UsuarioInstituicaoRepository
        extends JpaRepository<UsuarioInstituicao, Integer> {

    List<UsuarioInstituicao> findByUsuarioIdUsuario(Integer idUsuario);

    List<UsuarioInstituicao> findByInstituicaoIdInstituicao(
            Integer idInstituicao);

    List<UsuarioInstituicao> findByPerfilIdPerfil(Integer idPerfil);

    Optional<UsuarioInstituicao>
    findByUsuarioIdUsuarioAndInstituicaoIdInstituicao(
            Integer idUsuario,
            Integer idInstituicao
    );
}
