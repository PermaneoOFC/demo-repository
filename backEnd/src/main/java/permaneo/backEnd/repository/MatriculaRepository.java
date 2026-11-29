package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Matricula;

public interface MatriculaRepository extends JpaRepository<Matricula, Integer> {
}
