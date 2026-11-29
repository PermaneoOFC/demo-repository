package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.ConfiguracaoFrequencia;

public interface ConfiguracaoFrequenciaRepository extends JpaRepository<ConfiguracaoFrequencia, Integer> {
    java.util.Optional<ConfiguracaoFrequencia> findByIdInstituicao(Integer instituicao);
}
