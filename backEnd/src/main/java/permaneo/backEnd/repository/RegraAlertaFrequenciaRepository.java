package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import permaneo.backEnd.model.RegraAlertaFrequencia;

public interface RegraAlertaFrequenciaRepository extends JpaRepository<RegraAlertaFrequencia, Integer> {
    java.util.List<RegraAlertaFrequencia> findByIdInstituicaoAndAtivaTrueOrderByPercentualFaltasDesc(Integer instituicao);
}
