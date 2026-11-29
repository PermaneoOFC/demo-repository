package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Disciplina;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Integer> {
}
