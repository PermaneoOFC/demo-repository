package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Integracao;

public interface IntegracaoRepository extends JpaRepository<Integracao, Integer> {
}
