package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.Alerta;

public interface AlertaRepository extends JpaRepository<Alerta, Integer> {
    java.util.List<Alerta> findByIdInstituicaoAndIdAlunoAndTipoAlertaAndPeriodoInicioAndPeriodoFim(Integer instituicao, Integer aluno, String tipo, java.time.LocalDate inicio, java.time.LocalDate fim);
}
