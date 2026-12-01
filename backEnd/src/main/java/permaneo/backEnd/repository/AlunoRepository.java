package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Integer> {
}
