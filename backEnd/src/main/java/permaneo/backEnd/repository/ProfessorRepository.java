package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Professor;

public interface ProfessorRepository extends JpaRepository<Professor, Integer> {
}
