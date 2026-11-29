
package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmailUsuario(String emailUsuario);

    boolean existsByEmailUsuario(String emailUsuario);
}
