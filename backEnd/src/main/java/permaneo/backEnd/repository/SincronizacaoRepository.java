package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Sincronizacao;

public interface SincronizacaoRepository extends JpaRepository<Sincronizacao, Integer> {
}
