package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import permaneo.backEnd.model.Frequencia;

import java.util.List;

@Repository
public interface FrequenciaRepository extends JpaRepository<Frequencia, Integer> {

    // Busca frequências de uma matrícula
    List<Frequencia> findByIdMatricula(Integer idMatricula);

    // Busca frequências de uma aula
    List<Frequencia> findByIdAula(Integer idAula);

    // Verifica se já existe frequência para essa aula e matrícula
    boolean existsByIdAulaAndIdMatricula(
            Integer idAula,
            Integer idMatricula
    );

    // Verifica se a aula existe
    @Query(value = """
        SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END
        FROM aula
        WHERE id_aula = :idAula
        """, nativeQuery = true)
    int existeAula(@Param("idAula") Integer idAula);

    // Verifica se a matrícula existe e está ativa
    @Query(value = """
        SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END
        FROM matricula
        WHERE id_matricula = :idMatricula
        AND status_matricula = 'ATIVA'
        """, nativeQuery = true)
    int existeMatriculaAtiva(@Param("idMatricula") Integer idMatricula);

    // Verifica se a matrícula pertence à turma da aula
    @Query(value = """
        SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END
        FROM aula a
        INNER JOIN turma_professor tp
            ON a.id_turma_professor = tp.id_turma_professor
        INNER JOIN matricula m
            ON m.id_turma = tp.id_turma
        WHERE a.id_aula = :idAula
        AND m.id_matricula = :idMatricula
        """, nativeQuery = true)
    int pertenceMesmaTurma(
            @Param("idAula") Integer idAula,
            @Param("idMatricula") Integer idMatricula
    );
}
